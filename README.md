# SlashSword (Paper 1.21.11, Java 21)

Build:   gradle build        (jar ends up in build/libs/)
Test:    gradle runServer    (starts a Paper 1.21.11 test server)
Install: drop the jar into your server's plugins/ folder.

Use:  /slashsword          gives you the Stormcleaver
      /slashsword reload   reloads plugins/SlashSword/config.yml

Build without installing anything (GitHub Actions):
  1. Create a GitHub repo and upload all files in this folder (including the hidden .github folder).
  2. Open the repo's Actions tab, wait for "Build plugin" to finish.
  3. Open that run and download the "SlashSword-jar" artifact (a zip containing the .jar).
