cd doc
rm .DS_Store
zip -r docs.zip .
zip -d docs.zip "__MACOSX*"
zip -d docs.zip ".DS_STORE"