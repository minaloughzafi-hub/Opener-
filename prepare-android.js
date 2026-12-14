// يجهّز مشروع أندرويد: ملفات الويب + مكتبة JSZip + الكود الأصلي (Java)
const fs = require('fs');
const path = require('path');
const cp = require('child_process');

fs.mkdirSync('www', { recursive: true });
for (const f of ['index.html', 'manifest.json', 'icon.png']) {
  fs.copyFileSync(f, path.join('www', f));
}
fs.copyFileSync('node_modules/jszip/dist/jszip.min.js', 'www/jszip.min.js');

if (!fs.existsSync('android')) cp.execSync('npx cap add android', { stdio: 'inherit' });

const javaDir = 'android/app/src/main/java/com/zipview/app';
fs.mkdirSync(javaDir, { recursive: true });
for (const f of ['MainActivity.java', 'FilesPlugin.java']) {
  fs.copyFileSync(f, path.join(javaDir, f));
}

const mf = 'android/app/src/main/AndroidManifest.xml';
let xml = fs.readFileSync(mf, 'utf8');
const perm = '<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />';
if (!xml.includes('WRITE_EXTERNAL_STORAGE')) xml = xml.replace('<application', perm + '\n    <application');
if (!xml.includes('supportsRtl')) xml = xml.replace('<application', '<application android:supportsRtl="true"');
fs.writeFileSync(mf, xml);
console.log('Android project ready');
