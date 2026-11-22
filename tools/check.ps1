$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$classes = Join-Path $root 'build/engine-check'
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$src = Join-Path $root 'app/src/main/java/fr/postale/pelican'
& javac -encoding UTF-8 -d $classes "$src/CruiseClock.java" "$src/Atlas.java" "$src/Ride.java" "$src/SwipeInput.java" "$src/Outfitters.java" "$PSScriptRoot/RideCheck.java"
if ($LASTEXITCODE) { exit $LASTEXITCODE }
& java -cp $classes fr.postale.pelican.RideCheck
exit $LASTEXITCODE
