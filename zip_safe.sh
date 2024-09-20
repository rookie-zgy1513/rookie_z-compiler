cd src
rm .DS_Store
zip -r compiler.zip .
zip -d compiler.zip "__MACOSX*"
zip -d compiler.zip ".DS_STORE"