param([string]$OutputDirectory = (Join-Path $PSScriptRoot '../src/main/resources/priestprototype/images/potions'))
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null
foreach ($kind in @('holy_oil', 'mirror_heart')) {
    $bitmap = [System.Drawing.Bitmap]::new(64, 64)
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $graphics.Clear([System.Drawing.Color]::Transparent)
    if ($kind -eq 'holy_oil') {
        $graphics.FillRectangle([System.Drawing.Brushes]::White, 30, 27, 4, 18)
        $graphics.FillRectangle([System.Drawing.Brushes]::White, 25, 32, 14, 4)
    } else {
        $pen = [System.Drawing.Pen]::new([System.Drawing.Color]::White, 2)
        $points = [System.Drawing.PointF[]]@([System.Drawing.PointF]::new(32,26), [System.Drawing.PointF]::new(40,35), [System.Drawing.PointF]::new(32,44), [System.Drawing.PointF]::new(24,35))
        $graphics.DrawPolygon($pen, $points)
        $graphics.DrawLine($pen, 32, 28, 32, 42)
        $pen.Dispose()
    }
    $bitmap.Save((Join-Path $OutputDirectory ($kind + '_mark.png')), [System.Drawing.Imaging.ImageFormat]::Png)
    $graphics.Dispose()
    $bitmap.Dispose()
}
