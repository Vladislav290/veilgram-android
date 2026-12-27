# Draws the logo for make-icons.py: square.png, round.png and mark.png (white, no background).
# Usage: pwsh -STA -File render-logo.ps1 -Out <folder>
param([Parameter(Mandatory)][string]$Out)
Add-Type -AssemblyName PresentationCore, WindowsBase
New-Item -ItemType Directory -Force $Out | Out-Null
$right = 'M398,128 C408.5,128 415,138.8 410.3,148.2 L296.5,375.8 C279.8,409.2 232.2,409.2 215.5,375.8 L201.2,347.2 C196.6,338 196.8,327.1 201.7,318 L292.4,149.5 C299.4,136.3 313,128 328,128 Z'
$left = 'M114,128 C103.5,128 97,138.8 101.7,148.2 L215.5,375.8 C223.8,392.5 239.9,400.85 256,400.85 C264,400.85 271.3,398.8 277.8,395 L219.2,149.5 C212.3,136.3 198.6,128 183.7,128 Z'
function New-Brush($x1, $y1, $x2, $y2, $stops) {
	$g = [Windows.Media.LinearGradientBrush]::new(); $g.MappingMode = 'Absolute'
	$g.StartPoint = [Windows.Point]::new($x1, $y1); $g.EndPoint = [Windows.Point]::new($x2, $y2)
	foreach ($s in $stops) { $g.GradientStops.Add([Windows.Media.GradientStop]::new([Windows.Media.ColorConverter]::ConvertFromString($s[0]), $s[1])) }
	$g
}
foreach ($name in 'square', 'round', 'mark') {
	$v = [Windows.Media.DrawingVisual]::new(); $c = $v.RenderOpen(); $c.PushTransform([Windows.Media.ScaleTransform]::new(2, 2))
	$bg = New-Brush 72 24 440 488 @(@('#8B6CFF', 0), @('#5B3DF0', .55), @('#34209E', 1))
	if ($name -eq 'round') { $c.DrawEllipse($bg, $null, [Windows.Point]::new(256, 256), 246, 246) }
	if ($name -eq 'square') { $c.DrawRoundedRectangle($bg, $null, [Windows.Rect]::new(20, 20, 472, 472), 108, 108) }
	$c.PushTransform([Windows.Media.ScaleTransform]::new(.9, .9, 256, 256)); $c.PushTransform([Windows.Media.TranslateTransform]::new(0, -8))
	$a = if ($name -eq 'mark') { [Windows.Media.SolidColorBrush]::new([Windows.Media.Color]::FromArgb(150, 255, 255, 255)) } else { New-Brush 396 128 236 392 @(@('#C8FFFFFF', 0), @('#80C9BAFF', 1)) }
	$b = if ($name -eq 'mark') { [Windows.Media.Brushes]::White } else { New-Brush 118 138 270 392 @(@('#FFFFFFFF', 0), @('#FFE4DCFF', 1)) }
	$c.DrawGeometry($a, $null, [Windows.Media.Geometry]::Parse($right)); $c.DrawGeometry($b, $null, [Windows.Media.Geometry]::Parse($left)); $c.Close()
	$t = [Windows.Media.Imaging.RenderTargetBitmap]::new(1024, 1024, 96, 96, [Windows.Media.PixelFormats]::Pbgra32); $t.Render($v)
	$e = [Windows.Media.Imaging.PngBitmapEncoder]::new(); $e.Frames.Add([Windows.Media.Imaging.BitmapFrame]::Create($t))
	$f = [IO.File]::Create("$Out\$name.png"); $e.Save($f); $f.Dispose()
}
