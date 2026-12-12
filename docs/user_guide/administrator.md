# Administrator

This chapter is for members of the International Working Group who hold a User Account with the administrator role. You sign in, keep the Events and Voluntary Service Offers current and sign out again.

## Manage events
<!-- UC-002 spec=ec1345fb0746 text=0d8f1fc4c858 -->

Use this when you want to keep the published Event List current by adding new Events, correcting existing ones and removing Events that no longer belong on it.

**Before you start:** You are signed in with an Administrator Session (see "Sign in as administrator" below).

1. Open the Event List and choose to add a new Event.
2. You see an empty Event form with today's date pre-filled as the Display Date.
3. Enter the title, the Date Text as Visitors read it, the location, the Display Date and a formatted Description. Optionally enter a Short Name for the Public Address of the Event, and the First Day and Last Day of the Event.
4. Submit the form.
5. The platform records the Event and returns you to the Event List.

**If you change an existing Event:** Choose to edit the Event instead of adding one. You see the form filled with its current values. Change them and submit the form.

**If the entry is incomplete or invalid:** A mandatory value is missing, a value is too long, the Short Name is already used by another Event, or the First Day and Last Day are incomplete, unreadable or in the wrong order. The platform rejects the entry, keeps the values you typed and marks the fields that need correction. Correct them and submit again.

**If you remove an Event:** Choose to delete the Event. You see the Event and are asked to confirm the removal on a Confirmation Page. Confirm by submitting that form, and the Event is removed and you return to the Event List.

**If you do not confirm the removal:** Leave the Confirmation Page and the Event stays unchanged.

**If the Event no longer exists:** If you open its edit or delete page, or submit a change or removal, after it has been removed, you are told that the Event does not exist.

**If the Event cannot be stored or removed:** The incomplete change is discarded, so the previous state is preserved. For a change you see the form again with your values. For a removal you see the Confirmation Page again with the note that the Event could not be removed.

**If the submission does not come from the platform's own form:** The change is refused without looking at the values.

**If the Display Date has passed:** The Event is recorded, but it does not appear in the public Event List. It stays reachable under its Public Address.

**Good to know:**
- Only a signed-in Administrator may add, change or remove Events. Visitors can only read them.
- Title, Short Name, Date Text, location, Display Date and Description are mandatory. Title, Short Name, Date Text and location are limited to 255 characters each, the Description to 65535 characters.
- The Short Name forms the Public Address and must be unique. If you enter none, the platform derives one from the title, shortened to at most 252 characters, and appends a counter if the name is taken.
- Changing the title does not change the Short Name, so links that Visitors passed on keep working. Only editing the Short Name itself changes the Public Address, and the previous address then no longer leads to the Event. Emptying the Short Name while editing changes it too, because the platform derives a new one from the title.
- If the Display Date cannot be read as a date, the previously stored Display Date is kept. For a new Event this means the entry is rejected as incomplete.
- First Day and Last Day are optional, but only together. The Last Day must not lie before the First Day, and an Event of a single day has the same date in both. A value that cannot be read as a date rejects the entry. They are not compared with the Display Date or the Date Text and may lie in the past. An Event without them offers Visitors no Calendar Entry, and emptying both while editing removes that offer.
- Every addition, change and removal must come from a form the platform handed out to your browser. A request that merely carries a valid session is refused.
- Before a Description is stored, it is reduced to the Allow-List: text emphasis, headings, lists, tables, links, images and colours. Anything else is discarded. The editor in your browser is a convenience, not the boundary that is relied upon.
- An Event is removed only after you confirmed it on the separate Confirmation Page.

**Result:** The Event is added, changed or removed, and the public Event List reflects it immediately. An Event whose Display Date has passed is stored but not listed. If something failed, nothing was added, changed or removed.

## Manage voluntary service offers
<!-- UC-004 spec=80708195d728 text=63493aaab571 -->

Use this when you want to keep the published Voluntary Service Offers accurate by adding new ones, correcting existing ones and removing those that are no longer available.

**Before you start:** You are signed in with an Administrator Session (see "Sign in as administrator" below).

1. Open the Offer List and choose to add a new offer.
2. You see an empty offer form.
3. Enter the Organisation, the Organisation Link, the location and a formatted Description. Optionally enter a Short Name for the Public Address of the offer.
4. Submit the form.
5. The platform records the offer and shows you the updated Offer List.

**If you change an existing offer:** Choose to edit the offer instead of adding one. You see the form filled with its current values, including its Short Name. Change them and submit the form.

**If the entry is incomplete or invalid:** A mandatory value is missing, a value is too long, the Organisation Link is not a web address, or the Short Name you entered is already used by another offer. The platform rejects the entry, keeps the values you typed and marks the fields that need correction. Correct them and submit again.

**If you remove an offer:** Choose to delete the offer. You see the offer and are asked to confirm the removal on a Confirmation Page. Confirm by submitting that form, and the offer is removed and you see the updated Offer List.

**If you do not confirm the removal:** Leave the Confirmation Page and the offer stays unchanged.

**If the offer no longer exists:** If you open its edit or delete page, or submit a change or removal, after it has been removed, you are told that the offer does not exist.

**If the offer cannot be stored or removed:** The incomplete change is discarded, so the previous state is preserved. For a change you see the form again with your values. For a removal you see the Confirmation Page again with the note that the offer could not be removed.

**If the submission does not come from the platform's own form:** The change is refused without looking at the values.

**Good to know:**
- Only a signed-in Administrator may add, change or remove offers.
- Organisation, Organisation Link, location, Short Name and Description are mandatory, but you may leave the Short Name to the platform. Organisation, Organisation Link, location and Short Name are limited to 255 characters each, the Description to 65535 characters, the same limits as for Events.
- The Organisation Link is accepted only if it is a web address. Any other kind of address is rejected.
- No two offers may share a Short Name. An offer may carry the same Short Name as an Event, because Offer Pages and Event Pages have addresses of their own.
- If you enter no Short Name, the platform derives one from the Organisation followed by the location, shortened to at most 252 characters, and appends a counter if the name is taken. A Short Name you enter is stored as you entered it and only checked for uniqueness and length.
- Changing the Organisation or the location does not change the Short Name, so links that Visitors passed on keep working. Only editing the Short Name itself changes the Public Address, and the previous address then no longer leads to the offer. Emptying the Short Name while editing changes it too, because the platform derives a new one.
- Every addition, change and removal must come from a form the platform handed out to your browser, and a Description is reduced to the Allow-List before it is stored, exactly as for Events.
- An offer is removed only after you confirmed it on the separate Confirmation Page.

**Result:** The offer is added, changed or removed, and the Offer List and the Offer Page reflect it immediately. Every stored offer has a Short Name that no other offer uses. If something failed, nothing was added, changed or removed.

## Sign in as administrator
<!-- UC-006 spec=25780c78c642 text=86318c3cb9a3 -->

Use this when you want the Maintenance Functions for Events and Voluntary Service Offers to become available, and to give up that access again when you are finished.

**Before you start:** A User Account with the administrator role must exist. On a platform whose accounts are still empty, the Initial Administrator is created at start-up from the credentials the deployment supplies.

1. Open the sign-in page.
2. You see a form asking for user name and password.
3. Enter your user name and password and submit the form.
4. The platform sends you to the Start Page.
5. You now see the Maintenance Links for Events and Voluntary Service Offers.

**If the credentials are not recognised:** You see an error page saying that the sign-in failed. It does not say whether the name or the password was wrong. Start again at the sign-in page.

**If you are already signed in:** Opening the sign-in page or one of the general administration entries sends you to the Start Page without asking for credentials.

**If you want to sign out:** Submit the sign-out form shown in the navigation. The platform ends your session and confirms that you are signed out.

**If the session has already ended when you sign out:** You are sent to the Start Page.

**If you open a Maintenance Function without being signed in:** You are sent to the sign-in page. Continue with the form there.

**If you leave the session unused for too long:** After the idle period the session is no longer accepted. The next Maintenance Function you open leads to the sign-in page.

**Good to know:**
- Access depends on the administrator role of your account, not on being signed in alone.
- Maintenance Links appear on the public pages only while you have an Administrator Session.
- You stay signed in across pages until you sign out or the session expires. A session expires after 30 minutes without a request.
- Every sign-in attempt is noted in the operating records. A failed attempt is recorded prominently, with the name that was tried and where it came from.
- The session reaches the browser only over encrypted connections, out of reach of scripts in the page and out of requests that come from another website.
- You sign out only through the form the platform handed out to your browser, not by following a link.
- Two general administration entries need no knowledge of the sign-in address, one under the sign-in area and one at the top level of the site. Both lead you to the sign-in page if you are not signed in, and to the Start Page if you are.
- Every page offers a small "Anmelden" link at its bottom edge that leads to the sign-in page, so you do not have to know an address. While you are signed in, the link gives way to the running application version.
- Passwords are stored only in an irreversible form.

**Result:** You have an Administrator Session and the Maintenance Functions are accessible. After you sign out, the session is ended and they are no longer accessible. If signing in failed, no session exists and the Maintenance Functions stay inaccessible.
