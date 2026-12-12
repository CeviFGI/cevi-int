# Operator

This chapter is for the person who runs the deployment. You check which version of the application and which Schema Version are running. An Operator signs in like an Administrator (see the chapter for Administrators), because the Version Page requires an Administrator Session.

## Check the running version
<!-- UC-007 spec=08f638668ee7 text=0c5e80197812 -->

Use this when you want to check which version of the application is running and whether the deployment and its migrations match.

**Before you start:** You have an Administrator Session.

1. Open the Version Page.
2. You see the version of the application together with the Schema Version of the database.

**If you have no Administrator Session:** You are led to the sign-in page instead of being shown the versions.

**If you open an address the platform does not know:** You see a page explaining that the content does not exist, with the way back to the site.

**If the platform cannot produce the page:** You see a general error page.

**Good to know:**
- Both versions are shown so you can tell whether a deployment and its migrations match.
- While you have an Administrator Session, every page shows the application version at its bottom edge; choosing it opens the Version Page. Visitors without an Administrator Session never see it there.
- The Version Page is not public. It is meant for operators, and naming the exact versions to anyone who asks would make it easier to look up which published weaknesses apply.

**Result:** You have seen the version of the application and the Schema Version. Nothing was changed.
