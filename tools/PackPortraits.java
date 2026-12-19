import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
import javax.imageio.ImageIO;
import static java.awt.image.BufferedImage.TYPE_INT_ARGB;

/** Run with JDK 25: java tools/PackPortraits.java. Uses top-level PNGs only. */
public class PackPortraits {
    static Path root=Path.of("src/main/resources/priestprototype/images/cards");
    static Path work=Path.of("assets_work/card_art_75");
    static Path input=Path.of("../resource");
    static Map<String,String> ids=new LinkedHashMap<>(), types=new HashMap<>(), rarity=new HashMap<>();
    static void check(boolean ok, String message) { if(!ok) throw new IllegalStateException(message); }
    static String read(String file) throws Exception {return Files.readString(Path.of(file),StandardCharsets.UTF_8);}
    static void index() throws Exception {
        Matcher m=Pattern.compile("([A-Za-z0-9]+)\\\",\\d+,T\\.(\\w+),R\\.(\\w+),G\\.\\w+\\)").matcher(
            read("src/main/java/priestprototype/cards/V02CardSpec.java"));
        while(m.find()){
            types.put(m.group(1),m.group(2).toLowerCase(Locale.ROOT));
            rarity.put(m.group(1),m.group(3));
        }
        check(types.size()==71,"Reward pool changed");
        Matcher row=Pattern.compile("(?m)^\\|(\\d+)\\|([^|]+)\\|.priestprototype:(\\w+)").matcher(read("CARD_ID_MAP_OPEN_TEST.md"));
        while(row.find()){
            String key=String.format(Locale.ROOT,"%03d_%s",Integer.parseInt(row.group(1)),row.group(2));
            check(types.containsKey(row.group(3)),key);
            ids.put(key,row.group(3));
        }
        ids.put("打击","PriestStrike");ids.put("防御","PriestDefend");
        types.put("PriestStrike","attack");types.put("PriestDefend","skill");
        ids.put("回响","Echo");ids.put("烙印","Brand");
        types.put("Echo","skill");types.put("Brand","attack");
        check(ids.size()==75 && new HashSet<>(ids.values()).size()==75,"Incomplete ID table");
        String labels=read("src/main/resources/priestprototype/localization/zhs/CardStrings.json");
        for(var entry:ids.entrySet()){
            String name=entry.getKey().replaceFirst("^\\d+_","");
            check(Pattern.compile(":"+entry.getValue()+"\"\\s*:\\s*\\{\\s*\"NAME\"\\s*:\\s*\""+name+"\"").matcher(labels).find(),name);
        }
    }
    static BufferedImage load(Path p)throws Exception{return ImageIO.read(p.toFile());}
    static Graphics2D graphics(BufferedImage b){
        Graphics2D g=b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }
    static BufferedImage fit(BufferedImage art, BufferedImage mask) {
        int w=mask.getWidth(),h=mask.getHeight();
        BufferedImage tile=new BufferedImage(w,h,TYPE_INT_ARGB);
        Graphics2D g=graphics(tile);
        double scale=Math.max((double)w/art.getWidth(),(double)h/art.getHeight());
        int dw=(int)Math.ceil(art.getWidth()*scale),dh=(int)Math.ceil(art.getHeight()*scale);
        // Area averaging preserves thin lines when reducing the full-size originals.
        Image scaled=art.getScaledInstance(dw,dh,Image.SCALE_AREA_AVERAGING);
        g.drawImage(scaled,(w-dw)/2,(h-dh)/2,null);
        scaled.flush();
        g.setComposite(AlphaComposite.DstIn);
        g.drawImage(mask,0,0,null);
        g.dispose();
        return tile;
    }
    public static void main(String[] args)throws Exception{
        index();
        Files.createDirectories(work);
        Map<String,Path> sources=new HashMap<>();
        try(var stream=Files.newDirectoryStream(input,"*.png")){
            for(Path p:stream){
                String key=p.getFileName().toString().replaceFirst("\\.png$","").replaceFirst("^(\\d{3}_[^_]+)_.*$","$1");
                check(ids.containsKey(key)&&sources.put(key,p)==null,"Unmapped or duplicate: "+p);
            }
        }
        check(sources.keySet().equals(ids.keySet()),"Source set incomplete");
        var sheet=new BufferedImage(8*204,10*202,BufferedImage.TYPE_INT_RGB);
        var g=graphics(sheet);
        g.setColor(new Color(0x19171f));g.fillRect(0,0,sheet.getWidth(),sheet.getHeight());
        g.setFont(new Font("Microsoft YaHei",Font.PLAIN,16));
        int i=0;
        var rows=new StringBuilder("\ufeff源文件,卡牌ID,类型,稀有度,普通图,高清图\n");
        for(var e:ids.entrySet()){
            String id=e.getValue(),kind=types.get(id);
            Path p=sources.get(e.getKey());
            BufferedImage art=load(p);
            for(String suffix:new String[]{"","_p"}){
                BufferedImage mask=load(root.resolve(kind+"/default"+suffix+".png"));
                var tile=fit(art,mask);
                ImageIO.write(tile,"png",root.resolve(id+suffix+".png").toFile());
                if(suffix.isEmpty()){
                    int x=(i%8)*204,y=(i/8)*202;
                    g.drawImage(tile.getScaledInstance(190,144,Image.SCALE_AREA_AVERAGING),x+7,y+7,null);
                    String rank=rarity.getOrDefault(id,"BASIC");
                    g.setColor(new Color(rank.equals("RARE")?0xF2CB77:rank.equals("UNCOMMON")?0x8CE6FF:0xDDD9D4));
                    g.drawString(e.getKey(),x+14,y+175);
                }
            }
            rows.append(p.getFileName()+",priestprototype:"+id+","+kind+","+rarity.getOrDefault(id,"BASIC")+","+id+".png,"+id+"_p.png\n");
            i++;
        }
        g.dispose();
        ImageIO.write(sheet,"png",work.resolve("portraits.png").toFile());
        Files.writeString(work.resolve("mapping.csv"),rows);
        System.out.println("Packaged "+i+" pairs.");
    }
}
