val cleanPortal = lookup.portalUrl.trimEnd('/')
val encUser = java.net.URLEncoder.encode(lookup.username, "UTF-8")
val encPass = java.net.URLEncoder.encode(lookup.password, "UTF-8")
draft = TvListDraft(
    kind = TvListKind.LOGIN,
    address = cleanPortal,
    user = lookup.username,
    password = lookup.password,
    guide = "$cleanPortal/xmltv.php?username=$encUser&password=$encPass",
    name = "CanCU TV",
)
