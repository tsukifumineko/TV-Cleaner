param([string]$Destination = 'windows/runner/resources/app_icon.ico')
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
# Encode each size from the master, including 125%, 150% and 175% desktop scales.
$sizes = 16,20,24,28,32,36,40,44,48,56,60,64,72,80,96,128,256
$source = [Drawing.Image]::FromFile((Resolve-Path "$PSScriptRoot/../assets/icon/icon.png").Path)
$directory = [IO.MemoryStream]::new()
$writer = [IO.BinaryWriter]::new($directory)
$images = [IO.MemoryStream]::new()
try {
    $writer.Write([uint16]0)
    $writer.Write([uint16]1)
    $writer.Write([uint16]$sizes.Count)
    foreach ($size in $sizes) {
        $bitmap = [Drawing.Bitmap]::new($size,$size)
        $canvas = [Drawing.Graphics]::FromImage($bitmap)
        try {
            $canvas.InterpolationMode = [Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
            $canvas.PixelOffsetMode = [Drawing.Drawing2D.PixelOffsetMode]::Half
            $canvas.DrawImage($source, 0, 0, $size, $size)
            $offset = $images.Position
            $bitmap.Save($images, [Drawing.Imaging.ImageFormat]::Png)
            $writer.Write([byte]($size % 256))
            $writer.Write([byte]($size % 256))
            $writer.Write([uint16]0)
            $writer.Write([uint16]1)
            $writer.Write([uint16]32)
            $writer.Write([uint32]($images.Position - $offset))
            $writer.Write([uint32](6 + $sizes.Count * 16 + $offset))
        } finally {
            $canvas.Dispose()
            $bitmap.Dispose()
        }
    }
    $images.Position = 0
    $images.CopyTo($directory)
    [IO.File]::WriteAllBytes($ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Destination), $directory.ToArray())
} finally {
    $source.Dispose()
    $images.Dispose()
    $writer.Dispose()
}
