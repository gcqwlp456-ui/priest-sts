param(
    [Parameter(Mandatory = $true)]
    [string]$CharacterMaster,

    [string]$MasterOutputName = 'priest-master-v3.png',

    [string]$FallenMaster = '',

    [string]$RelicMaster = '',

    [switch]$CharacterPortraitsOnly
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$projectRoot = Split-Path -Parent $PSScriptRoot
$imageRoot = Join-Path $projectRoot 'src/main/resources/priestprototype/images'
$characterDir = Join-Path $imageRoot 'character'
$cardDir = Join-Path $imageRoot 'cards'
$relicDir = Join-Path $imageRoot 'relics'
$iconDir = Join-Path $projectRoot 'assets/sources/game-icons'
$generatedSourceDir = Join-Path $projectRoot 'assets/sources/generated'
if ([string]::IsNullOrWhiteSpace($FallenMaster)) {
    $FallenMaster = Join-Path $generatedSourceDir 'priest-fallen-v1.png'
}
if ([string]::IsNullOrWhiteSpace($RelicMaster)) {
    $RelicMaster = Join-Path $generatedSourceDir 'sacramental-chalice-relic-v1.png'
}

function New-Bitmap([int]$width, [int]$height) {
    return [System.Drawing.Bitmap]::new($width, $height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
}

function Save-Png($bitmap, [string]$path) {
    $parent = Split-Path -Parent $path
    if (-not (Test-Path -LiteralPath $parent)) {
        New-Item -ItemType Directory -Force -Path $parent | Out-Null
    }
    $bitmap.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
}

function New-GradientCanvas([int]$width, [int]$height, [System.Drawing.Color]$top, [System.Drawing.Color]$bottom) {
    $bitmap = New-Bitmap $width $height
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $rect = [System.Drawing.Rectangle]::new(0, 0, $width, $height)
    $brush = [System.Drawing.Drawing2D.LinearGradientBrush]::new($rect, $top, $bottom, 45.0)
    $graphics.FillRectangle($brush, $rect)
    $brush.Dispose()
    return @{ Bitmap = $bitmap; Graphics = $graphics }
}

function Get-VisibleBounds($source) {
    $left = $source.Width
    $top = $source.Height
    $right = -1
    $bottom = -1
    for ($y = 0; $y -lt $source.Height; $y++) {
        for ($x = 0; $x -lt $source.Width; $x++) {
            if ($source.GetPixel($x, $y).A -lt 24) { continue }
            $left = [Math]::Min($left, $x)
            $right = [Math]::Max($right, $x)
            $top = [Math]::Min($top, $y)
            $bottom = $y
        }
    }
    if ($right -lt $left) { throw 'The character source has no visible pixels.' }
    return [System.Drawing.Rectangle]::FromLTRB($left, $top, $right + 1, $bottom + 1)
}

function Draw-Contained($graphics, $source, [System.Drawing.Rectangle]$bounds,
    [System.Drawing.RectangleF]$target, [switch]$BottomAligned) {
    $scale = [Math]::Min($target.Width / $bounds.Width, $target.Height / $bounds.Height)
    $width = [single]($bounds.Width * $scale)
    $height = [single]($bounds.Height * $scale)
    $x = [single]($target.X + ($target.Width - $width) / 2.0)
    $y = [single]($target.Y + ($target.Height - $height) / 2.0)
    if ($BottomAligned) { $y = [single]($target.Bottom - $height) }
    $destination = [System.Drawing.Rectangle]::Round([System.Drawing.RectangleF]::new($x, $y, $width, $height))
    $graphics.DrawImage($source, $destination, $bounds, [System.Drawing.GraphicsUnit]::Pixel)
}

function Save-CharacterAssets {
    $source = [System.Drawing.Bitmap]::new($CharacterMaster)
    if (-not (Test-Path -LiteralPath $generatedSourceDir)) {
        New-Item -ItemType Directory -Force -Path $generatedSourceDir | Out-Null
    }
    $masterDestination = Join-Path $generatedSourceDir $MasterOutputName
    if ([System.IO.Path]::GetFullPath($CharacterMaster) -ne [System.IO.Path]::GetFullPath($masterDestination)) {
        Copy-Item -LiteralPath $CharacterMaster -Destination $masterDestination -Force
    }
    $bounds = Get-VisibleBounds $source

    # Original Spine characters have an on-screen body height around 212-288
    # logical pixels. Keep the full Priest silhouette in that same range and
    # bottom-align it so the feet stay on the combat floor while the head and
    # chalice move down naturally as the sprite becomes smaller.
    $player = New-Bitmap 300 380
    $g = [System.Drawing.Graphics]::FromImage($player)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.Clear([System.Drawing.Color]::Transparent)
    Draw-Contained $g $source $bounds ([System.Drawing.RectangleF]::new(40, 89, 220, 270)) -BottomAligned
    $g.Dispose()
    Save-Png $player (Join-Path $characterDir 'player.png')
    $player.Dispose()

    $portraitPack = New-GradientCanvas 1920 1080 ([System.Drawing.Color]::FromArgb(255, 8, 28, 34)) ([System.Drawing.Color]::FromArgb(255, 62, 39, 42))
    $g = $portraitPack.Graphics
    $halo = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(70, 80, 230, 225))
    $g.FillEllipse($halo, 730, 60, 760, 760)
    $halo.Dispose()
    Draw-Contained $g $source $bounds ([System.Drawing.RectangleF]::new(520, 26, 880, 1020))
    $g.Dispose()
    Save-Png $portraitPack.Bitmap (Join-Path $characterDir 'portrait.png')
    $portraitPack.Bitmap.Dispose()

    if (-not (Test-Path -LiteralPath $FallenMaster)) {
        throw "Fallen pose source not found: $FallenMaster"
    }
    $fallenSource = [System.Drawing.Bitmap]::new($FallenMaster)
    $fallenBounds = Get-VisibleBounds $fallenSource
    # Keep the fallen silhouette at the existing size and ground anchor.
    $corpse = New-Bitmap 512 512
    $g = [System.Drawing.Graphics]::FromImage($corpse)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.Clear([System.Drawing.Color]::Transparent)
    Draw-Contained $g $fallenSource $fallenBounds ([System.Drawing.RectangleF]::new(74, 330, 372, 162)) -BottomAligned
    $g.Dispose()
    $fallenSource.Dispose()
    Save-Png $corpse (Join-Path $characterDir 'corpse.png')
    $corpse.Dispose()

    if (-not $CharacterPortraitsOnly) { Save-CharacterExtras $source }
    $source.Dispose()
}

function Save-CharacterExtras($source) {
    # Match the four vanilla character buttons: a pale stone tile with a
    # loose, dark hand-drawn class emblem instead of a portrait crop. BaseMod
    # displays custom textures at a smaller raw scale than the built-ins, so
    # render the 120px design at 1.5x for equal on-screen dimensions.
    $button = New-Bitmap 180 180
    $g = [System.Drawing.Graphics]::FromImage($button)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.ScaleTransform(1.5, 1.5)
    $shadow = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(150, 34, 54, 58))
    $face = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(255, 187, 218, 214))
    $inner = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(255, 202, 229, 224))
    $g.FillRectangle($shadow, 15, 16, 94, 94)
    $g.FillRectangle($face, 11, 11, 96, 96)
    $g.FillRectangle($inner, 20, 20, 78, 78)
    $shadow.Dispose(); $face.Dispose(); $inner.Dispose()
    $lightPen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(255, 231, 245, 241), 7)
    $shadePen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(255, 112, 146, 147), 7)
    $g.DrawLine($lightPen, 14, 15, 104, 15); $g.DrawLine($lightPen, 15, 15, 15, 104)
    $g.DrawLine($shadePen, 16, 104, 104, 104); $g.DrawLine($shadePen, 104, 16, 104, 104)
    $lightPen.Dispose(); $shadePen.Dispose()
    $emblemPen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(255, 50, 66, 69), 5)
    $emblemPen.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
    $emblemPen.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
    $g.DrawEllipse($emblemPen, 36, 31, 48, 14)
    $g.DrawArc($emblemPen, 38, 34, 44, 39, 0, 180)
    $g.DrawLine($emblemPen, 60, 72, 60, 86)
    $g.DrawLine($emblemPen, 45, 91, 75, 91)
    $g.DrawEllipse($emblemPen, 54, 48, 12, 12)
    $g.DrawLine($emblemPen, 60, 21, 60, 29)
    $g.DrawLine($emblemPen, 56, 25, 64, 25)
    $emblemPen.Dispose(); $g.Dispose()
    Save-Png $button (Join-Path $characterDir 'button.png')
    $button.Dispose()

    foreach ($entry in @(@{Name='shoulder.png'; X=155; Y=5; W=730; H=730; Dark=0}, @{Name='shoulder2.png'; X=210; Y=70; W=650; H=650; Dark=1})) {
        $pack = New-GradientCanvas 500 500 ([System.Drawing.Color]::FromArgb(255, 10, 49, 55)) ([System.Drawing.Color]::FromArgb(255, 33, 24, 39))
        $pack.Graphics.DrawImage($source, [System.Drawing.Rectangle]::new(0, 0, 500, 500), [System.Drawing.Rectangle]::new($entry.X, $entry.Y, $entry.W, $entry.H), [System.Drawing.GraphicsUnit]::Pixel)
        if ($entry.Dark -eq 1) {
            $shade = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(70, 2, 8, 14))
            $pack.Graphics.FillRectangle($shade, 0, 0, 500, 500)
            $shade.Dispose()
        }
        $pack.Graphics.Dispose()
        Save-Png $pack.Bitmap (Join-Path $characterDir $entry.Name)
        $pack.Bitmap.Dispose()
    }
}

function Save-CardArt([string]$cardId, [string]$iconName, [string]$topHex, [string]$bottomHex, [int]$seed) {
    $top = [System.Drawing.ColorTranslator]::FromHtml($topHex)
    $bottom = [System.Drawing.ColorTranslator]::FromHtml($bottomHex)
    $pack = New-GradientCanvas 500 380 $top $bottom
    $g = $pack.Graphics
    $random = [System.Random]::new($seed)
    for ($i = 0; $i -lt 16; $i++) {
        $alpha = $random.Next(12, 42)
        $brush = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb($alpha, 180, 245, 235))
        $size = $random.Next(35, 170)
        $g.FillEllipse($brush, $random.Next(-30, 480), $random.Next(-30, 350), $size, $size)
        $brush.Dispose()
    }
    $rayPen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(48, 232, 199, 116), 4)
    for ($i = 0; $i -lt 9; $i++) {
        $g.DrawLine($rayPen, 250, 190, $random.Next(0, 500), $random.Next(0, 380))
    }
    $rayPen.Dispose()
    $disc = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(105, 4, 15, 24))
    $g.FillEllipse($disc, 105, 45, 290, 290)
    $disc.Dispose()
    $rim = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(180, 232, 199, 116), 7)
    $g.DrawEllipse($rim, 110, 50, 280, 280)
    $rim.Dispose()
    $icon = [System.Drawing.Bitmap]::new((Join-Path $iconDir ($iconName + '.png')))
    $g.DrawImage($icon, 145, 85, 210, 210)
    $icon.Dispose(); $g.Dispose()

    Save-Png $pack.Bitmap (Join-Path $cardDir ($cardId + '_p.png'))
    $small = New-Bitmap 250 190
    $smallGraphics = [System.Drawing.Graphics]::FromImage($small)
    $smallGraphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $smallGraphics.DrawImage($pack.Bitmap, 0, 0, 250, 190)
    $smallGraphics.Dispose()
    Save-Png $small (Join-Path $cardDir ($cardId + '.png'))
    $small.Dispose(); $pack.Bitmap.Dispose()
}

function Save-ChaliceAssets {
    if (-not (Test-Path -LiteralPath $RelicMaster)) {
        throw "Sacramental Chalice relic source not found: $RelicMaster"
    }

    $master = [System.Drawing.Bitmap]::new($RelicMaster)
    # The generated master has a genuine alpha channel. Crop its transparent
    # margin once, then keep the 128px relic silhouette close to the vanilla
    # 36x64 Bloody Chalice instead of filling the entire texture like a badge.
    $sourceRect = [System.Drawing.Rectangle]::new(199, 25, 850, 1224)
    foreach ($entry in @(
        @{ Size = 128; X = 39; Y = 27; W = 50; H = 72; Path = 'SacramentalChalice.png' },
        @{ Size = 256; X = 78; Y = 54; W = 100; H = 144; Path = 'large/SacramentalChalice.png' }
    )) {
        $bitmap = New-Bitmap $entry.Size $entry.Size
        $g = [System.Drawing.Graphics]::FromImage($bitmap)
        $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
        $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
        $g.Clear([System.Drawing.Color]::Transparent)
        $targetRect = [System.Drawing.Rectangle]::new($entry.X, $entry.Y, $entry.W, $entry.H)
        $g.DrawImage($master, $targetRect, $sourceRect, [System.Drawing.GraphicsUnit]::Pixel)
        $g.Dispose()
        Save-Png $bitmap (Join-Path $relicDir $entry.Path)
        $bitmap.Dispose()
    }

    $outline = New-Bitmap 128 128
    $g = [System.Drawing.Graphics]::FromImage($outline)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.Clear([System.Drawing.Color]::Transparent)
    $attributes = [System.Drawing.Imaging.ImageAttributes]::new()
    $matrix = [System.Drawing.Imaging.ColorMatrix]::new()
    $matrix.Matrix00 = 0; $matrix.Matrix11 = 0; $matrix.Matrix22 = 0
    $matrix.Matrix33 = 1
    $matrix.Matrix40 = 1; $matrix.Matrix41 = 1; $matrix.Matrix42 = 1
    $attributes.SetColorMatrix($matrix)
    $g.DrawImage($master, [System.Drawing.Rectangle]::new(38, 26, 52, 74), $sourceRect.X, $sourceRect.Y, $sourceRect.Width, $sourceRect.Height, [System.Drawing.GraphicsUnit]::Pixel, $attributes)
    $attributes.Dispose(); $g.Dispose()
    Save-Png $outline (Join-Path $relicDir 'SacramentalChaliceOutline.png')
    $outline.Dispose(); $master.Dispose()

    # The mod badge is a separate UI identity asset and intentionally retains
    # the compact vector-like chalice mark instead of reusing the relic render.
    $icon = [System.Drawing.Bitmap]::new((Join-Path $iconDir 'jeweled-chalice.png'))
    $badgePack = New-GradientCanvas 80 80 ([System.Drawing.Color]::FromArgb(255, 8, 68, 72)) ([System.Drawing.Color]::FromArgb(255, 74, 35, 62))
    $badgePack.Graphics.DrawImage($icon, 10, 10, 60, 60)
    $badgePack.Graphics.Dispose()
    Save-Png $badgePack.Bitmap (Join-Path $imageRoot 'badge.png')
    $badgePack.Bitmap.Dispose(); $icon.Dispose()
}

Save-CharacterAssets
if ($CharacterPortraitsOnly) {
    Write-Host 'Character portraits generated successfully.'
    return
}

$cards = @(
    @('PriestStrike','rune-sword','#321326','#8A293F'),
    @('PriestDefend','shield-reflect','#092E3D','#146B73'),
    @('ShadowImprint','mirror-mirror','#23153F','#16616A'),
    @('MindFlay','brain','#35113F','#7B2455'),
    @('Penance','prayer','#172B3A','#6B4730'),
    @('HolyLight','holy-symbol','#124B55','#B08332'),
    @('GlimpseMystery','templar-eye','#112F47','#326A78'),
    @('HeresyGospel','evil-book','#341232','#8A3C38'),
    @('ManyFaces','minions','#123B43','#5B6851'),
    @('ImperfectCopy','ghost-ally','#181C3E','#275E67'),
    @('SharedPain','broken-heart-zone','#3A1226','#7E2430'),
    @('FinalSermon','book-aura','#3D243F','#A26A2D'),
    @('SacredBolt','holy-symbol','#153D55','#3C9F9B'),
    @('PenitentBlow','rune-sword','#3B242A','#A65A39'),
    @('RadiantVerdict','book-aura','#51351D','#D1A339')
)

for ($i = 0; $i -lt $cards.Count; $i++) {
    Save-CardArt $cards[$i][0] $cards[$i][1] $cards[$i][2] $cards[$i][3] (311 + $i * 37)
}

Save-ChaliceAssets
Write-Host 'Visual assets generated successfully.'
