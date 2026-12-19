# 第三方素材与工具说明

## Game-icons.net 卡牌与 Mod badge 图标

12 张卡和 Mod badge 使用了 Game-icons.net 上由 **Lorc** 创作的图标，许可为 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/)。原始页面与许可均已在线核对。`jeweled-chalice` 现在只用于 Mod badge，不再用于圣餐杯遗物本体。

- 来源：[Game-icons.net](https://game-icons.net/)
- 作者：[Lorc](https://lorcblog.blogspot.com/)
- 本项目使用：`rune-sword`、`shield-reflect`、`mirror-mirror`、`brain`、`prayer`、`holy-symbol`、`templar-eye`、`evil-book`、`minions`、`ghost-ally`、`broken-heart-zone`、`book-aura`、`jeweled-chalice`
- 原始下载文件和归属说明：`assets/sources/game-icons/`
- 修改内容：缩放、重新配色、渐变背景、光晕、边框和装饰性几何构图

## BasicMod / DefaultMod 模板素材

本项目保留的卡框、能量球与通用 UI 纹理由 Alchyr/BasicMod 所采用的 DefaultMod 模板衍生，依据仓库所附 MIT License 使用。项目根目录保留原模板的 `LICENSE`。

- BasicMod：<https://github.com/Alchyr/BasicMod>
- DefaultMod：<https://github.com/Gremious/StS-DefaultModBase>

## 原创美少女牧师立绘

以下记录牧师历次立绘的来源、编辑方式和游戏资源的派生过程。

生成模式：内置图像生成工具；先生成原创角色，随后以 `style-transfer` 编辑模式保留角色身份与设计，仅重绘表现风格，并输出透明背景。

最终生成提示词：

> Use case: stylized-concept. Asset type: full-body combat sprite and character-selection portrait for an original Slay the Spire mod. Create an original beautiful young adult anime priestess heroine, clearly age 20+, elegant and battle-ready, holding a silver sacramental chalice glowing with pale cyan holy light. Long dark-teal hair with soft gold ornaments, expressive turquoise eyes, modest layered ivory-and-teal clerical robes with muted gold trim, short shoulder cape, leather boots, small prayer-book charm, graceful confident pose facing three-quarters right. Polished hand-painted anime fantasy game illustration, strong readable silhouette, full body, transparent background, no text, logo, watermark, or copyrighted character likeness.

透明背景编辑提示词：

> Remove the entire painted background and return the priestess as a clean isolated cutout with genuine transparent alpha. Preserve the exact same adult anime priestess, face, teal hair, ivory-and-teal robes, pose, silver glowing chalice, colors, proportions and all costume details; change only the background.

最终源图：`assets/sources/generated/priest-master-v2.png`。高分辨率源图不进入运行时 JAR。

### 2026-10-12 风格重绘

根据用户提供的美术方向，以 `priest-master-v2.png` 为唯一角色参考进行身份保持式重绘。最终提示词如下：

> Use case: style-transfer. Asset type: full-body 2D character illustration for the Slay the Spire mod "Priest Prototype", used as combat sprite and character-selection art. Input image: Image 1 is the authoritative edit target and original character identity. Primary request: Redraw the same original Priest character using this visual direction: High-quality 2D anime fantasy character illustration, elegant mature anime aesthetics, stylized slender anatomy with graceful body proportions, delicate oval face, expressive almond-shaped eyes, small refined nose and mouth, soft facial features, flowing layered hair with sculpted strands, clean and confident dark linework, varying line weight, crisp outer contours, refined interior details, hybrid cel shading with large well-defined shadow shapes and subtle soft gradients, sophisticated color blocking, luminous skin highlights, rich yet controlled saturation, ornate dark fantasy costume design, layered fabrics, fitted silhouettes, decorative metallic accessories, graceful and expressive pose, striking readable silhouette, polished hand-drawn digital illustration, highly appealing character design, professional 2D game character artwork. Identity and design invariants: Preserve the same clearly adult woman, the same long dark-teal hair, turquoise eyes, delicate facial identity, ivory-and-deep-teal layered priest robes with ornate muted-gold trim, short shoulder cape, fitted dark leather elements, prayer-book ornament at the hip, silver-gold sacramental chalice with pale cyan magic glow, and the same graceful three-quarter-right full-body pose. Preserve the recognizable color palette, costume construction, prop, hair direction, and silhouette. This is a rendering-quality redraw, not a new character redesign. Composition: Exactly one character, full body from hair ornament through both boots, centered, no cropping, generous transparent padding around hair, sleeves, chalice, and hem. Strong readable silhouette at small game-sprite scale. Transparent background with real alpha. Tone: Mature, elegant, sacred dark fantasy, confident and serene, tasteful and non-sexualized. Constraints: No text, no logo, no watermark, no scenery, no frame, no floor shadow, no opaque backdrop, no copyrighted character likeness. Avoid: photorealism, 3D render, painterly blur, chibi, childlike proportions, excessive sexualization, altered costume, altered colors, missing chalice, extra characters, extra limbs, malformed hands, cropped boots or hair.

风格重绘最终源图：`assets/sources/generated/priest-master-v3.png`。该图含真实透明通道；高分辨率源图不进入运行时 JAR。

### 用户定稿设定图与透明背景提取

2026-10-12，用户提供 `赤足圣女与金色圣杯.png` 作为新版正式设定。未经编辑的备份保存为 `assets/sources/generated/priest-master-user-original.png`；项目使用的透明版保存为 `assets/sources/generated/priest-master-user-v1.png`。

生成模式：OpenAI 内置图像编辑工具，`background-extraction`。

最终编辑提示词：

> Use case: background-extraction. Asset type: full-body transparent combat sprite and character-selection artwork for the Priest Prototype game mod. Input image: Image 1 is the authoritative edit target supplied by the user. Primary request: Remove only the entire flat gray background and return the character as a clean isolated cutout with genuine transparent alpha. Subject invariants: Preserve the exact same clearly adult fantasy priestess, face, expression, body proportions, long teal hair, white-and-teal costume, gold ornaments, bare feet, pose, hand shapes, oversized gold-and-white chalice, painterly anime rendering, colors, crop, and every visible design detail. Composition: Keep the complete figure and chalice from the top ornament to every toe. Do not crop or enlarge. Preserve transparent padding around the silhouette. Constraints: Change only the background. One character. No added clothing, no removed clothing, no anatomy changes, no pose changes, no new effects, no floor shadow, no text, logo, frame, or watermark. Avoid: redesign, beautification, style transfer, smoothing, repainting, opaque or checkerboard background, gray halo, missing hair strands, missing toes, altered chalice.

派生脚本：`tools/GenerateVisualAssets.ps1`。

### 2026-11-30 金发牧师

当前站姿以用户提供的金发牧师插画为编辑目标，通过 OpenAI 内置图像工具去除底色并调整为朝右。倒地图以新站姿为角色参考，沿用旧倒地图的横卧布局。两份透明母图为 `assets/sources/generated/priest-blonde-standing-v1.png` 和 `assets/sources/generated/priest-blonde-fallen-v1.png`。

站姿编辑提示词：

> Use case: background-extraction. Image 1 is the exact game sprite to edit. Extract the entire existing adult anime priest character and her golden chalice, including the tips of the veil and both boots. Remove the plain gray backdrop completely and output true transparent RGBA, including all negative spaces between the silhouette. No backdrop, floor shadow, halo, effects or checkerboard. Keep the supplied artwork, pose, exact facial features, costume, proportions, colors and shading as close as possible. Apply a literal horizontal flip of the whole artwork so the gold chalice is on the viewer's RIGHT, and the head and gaze point towards the RIGHT edge of the screen. Leave a small transparent margin on every edge. One full-body sprite, no cropping, text, or decorative elements.

倒地生成提示词：

> Use case: identity-preserve. Make a dedicated horizontally lying defeat pose for the adult anime Priest in Image 1 (identity and rendering reference). Image 2 is the project's old sprite and is the reference only for the relaxed side-lying pose, framing and head-to-right layout. Use exclusively Image 1's recognizable blonde hair, black veil with white headband, black and white costume, boots, expression design and antique gold chalice. She has collapsed gently to the ground with her legs and boots to the left, head to the right, eyes closed, one arm resting near the gold chalice that has tipped beside her right hand. Non-graphic, no injuries, conventional game defeat sprite, physically grounded with a low horizontal contour. Keep the anime coloring and lines close to Image 1. Entire figure and prop visible, horizontal composition, generous transparent margins. True RGBA transparent, no floor, shadow, colored background, effects, labels or other objects.

### 圣餐杯遗物重绘

2026-10-13，以用户定稿立绘中的圣杯为设计参考，使用 OpenAI 内置图像生成工具制作独立透明遗物母图。最终源图为 `assets/sources/generated/sacramental-chalice-relic-v1.png`，运行时由 `tools/GenerateVisualAssets.ps1` 派生常规图、大图和白色轮廓图。

最终生成提示词：

> Use case: stylized-concept. Asset type: transparent 2D roguelike game relic icon master, intended to be downscaled to a 128x128 Slay the Spire-style relic texture. Use the Priest character art only as a design reference for the golden-and-white sacramental chalice she carries; do not include the character. Redraw that chalice as a standalone, genuinely finished magical relic rather than a placeholder icon: an ornate sacred chalice with a broad luminous ivory-white bowl, worn warm-gold rim and stem, a four-point star ornament on the bowl, and the tall cross-like four-point finial from the reference; slight three-quarter view and stable pedestal foot. Hand-painted dark fantasy roguelike item art, chunky expressive brushwork, irregular ink-like dark brown contour, simplified readable shapes, subtle asymmetry, aged metal texture, small bright cream highlights and restrained teal magical glimmer inside the cup. One centered object only, generous transparent margin, compact silhouette, entire chalice visible and readable at roughly 70 pixels tall. No circular badge, frame, plaque, character, hands, text, watermark or cast shadow outside the object; genuinely transparent background and corners.

### 镜像圣杯敌方 Sprite

2026-10-14，使用 OpenAI 内置图像生成工具创建原创透明「镜像圣杯」敌方单位。源图与运行时纹理分别保存为 `assets/sources/generated/mirror-chalice-v1.png` 和 `src/main/resources/priestprototype/images/monsters/mirror_chalice.png`；运行时由代码固定缩放，不复用母体或牧师立绘。

最终生成提示词：

> Use case: stylized-concept. Asset type: 2D enemy sprite for a dark fantasy roguelike card battler. Primary request: an original small enchanted Mirror Chalice used as a hostile enemy unit. Scene/backdrop: genuinely transparent background, no floor plane, no rectangular backdrop. Subject: one compact ornate ceremonial chalice, symmetrical and front-facing at a slight three-quarter angle; polished pale gold rim and stem, luminous white-silver mirrored bowl with subtle cracked mirror facets; restrained teal-cyan magical flame and wisps rising from the cup; a faint violet shadow aura beneath it; unmistakable cup silhouette at small game scale. Style/medium: polished hand-painted 2D game sprite, crisp readable outer contour, stylized dark fantasy, controlled painterly shading, close to the visual readability of classic hand-painted roguelike enemies while remaining fully original. Composition/framing: single object centered, generous transparent padding on all sides, object fills about 68% of square canvas, visual mass kept low enough that intent icon and health bar can sit above it. Lighting/mood: mystical cool glow from inside the bowl, warm metallic highlights, ominous but elegant. Color palette: pale gold, ivory silver, teal-cyan glow, very restrained violet accents. Constraints: actual transparent alpha background; no text; no letters; no UI frame; no character; no hands; no pedestal; no environment; no watermark; one chalice only; clean silhouette; readable when downscaled to roughly 110x130 pixels.

#### 2026-10-15 暗黑风格定稿

根据测试反馈，以第一版为编辑目标重新绘制材质与魔法配色。两版源图均保留用于回滚，暗黑版源图为 `assets/sources/generated/mirror-chalice-dark-v2.png`。

生成模式：OpenAI 内置图像编辑工具，`precise-object-edit`，透明背景。

最终编辑提示词：

> Use case: precise-object-edit. Asset type: transparent enemy sprite for a 2D dark-fantasy deckbuilding game. Input images: Image 1 is the edit target and establishes the exact chalice silhouette, centered composition, proportions, and transparent cutout. Primary request: restyle only this mirror chalice into a distinctly dark, hostile artifact that strongly contrasts with a bright holy golden chalice. Subject: the same small ornate chalice, but forged from blackened iron and smoky obsidian glass; tarnished antique dark-gold edge accents only, subtle hairline cracks, thornlike gothic details, and a deep violet-black spectral flame rising from the bowl. Add a restrained cold cyan rim light and faint magenta corruption wisps so the silhouette remains readable at small game scale. Style/medium: polished hand-painted 2D dark fantasy game sprite, crisp irregular inked contours, painterly texture, controlled highlights, visually compatible with a stylized roguelike card game's monster art. Composition/framing: preserve the full chalice centered with generous transparent padding; front three-quarter symmetry; strong compact silhouette; no cropping. Lighting/mood: ominous low-key lighting, cursed mirror magic, readable dark-metal highlights. Color palette: obsidian black, charcoal, tarnished dark gold, deep violet, restrained cyan and magenta emissive accents. Avoid bright white glass and dominant polished yellow gold. Constraints: change only materials, palette, ornament mood, and magical flame treatment; preserve the overall chalice shape, size relationship, proportions, and centered pose; genuinely transparent background with clean alpha edges; no floor, no cast shadow, no scenery, no frame, no text, no symbols, no logo, no watermark; no extra objects or creatures.

#### 2026-11-30 金发牧师版镜像圣杯

以旧敌方贴图为布局参照，以新立绘里的手持圣杯为造型参照，使用 OpenAI 内置图像工具制作暗色镜像。透明母图保存在 `assets/sources/generated/mirror-chalice-priest-v3.png`，运行时使用缩放至 512×512 的 `src/main/resources/priestprototype/images/monsters/mirror_chalice.png`。

> Use case: precise-object-edit. Asset: a single transparent dark fantasy enemy sprite, the Mirror Chalice. Image 1 is the old sprite to replace: use its square framing, center, vertical footprint, and floor anchor only. Image 2 is the shape reference: use only the gold cup held by the priest, and draw no person, hands, clothing or other props. Build a hostile reflection of that simple antique cup: smooth thick oval lip, deep tapered slightly fluted bowl with a subtle engraved seam, short knotted stem, broad circular foot, glossy inky liquid with one drip down the bowl. Finish in blackened bronze with muted old-gold edge highlights and restrained luminous cool indigo-violet vapor. Give the physical cup good value contrast and a strong broad silhouette readable at about 120 pixels wide, with broad hand-painted forms and minimal small details. No thorn crown, jewels, wings, face, legs, detached sparks, platform, floor shadow, text, or border. Center the cup and keep the foot near 95 percent of a square canvas. Combined cup and compact flame occupy about 62–67 percent of the canvas width and 90 percent of its height, with clean alpha padding on every edge. Actual transparent RGBA background.
