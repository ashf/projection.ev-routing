#!/system/bin/sh
# Early refusal; LivePatch itself checks the app's build and the native libraries when it builds the outputs
# (lp-lib puts the reason on the installer's line). The installer shows only "preinstall failed rc=N",
# so each refusal has its own code: 2 an old package's backup, 3 an app that is not an odex.
for _old in carplay.session projection.tbt enhanced.projection enhanced.projection.universal; do
    if [ -d "/data/nemesis/backup/$_old" ]; then
        echo "uninstall $_old first (it edits /system directly)"
        exit 2
    fi
done
./bin/livepatch dexsig /system/app/Iap2ServerApp.odex >/dev/null 2>&1 || { echo "Iap2ServerApp.odex missing or not an odex"; exit 3; }
exit 0
