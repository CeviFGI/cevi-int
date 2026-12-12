# Use Case: Manage Events

## Overview

**Use Case ID:** UC-002
**Use Case Name:** Manage Events
**Primary Actor:** Administrator
**Goal:** An administrator keeps the published list of international events current by adding new events, correcting existing ones and removing events that no longer belong on the list.
**Trigger:** The administrator wants to add, correct or remove an event.
**Status:** Approved

**Requirements:** [FR-004, FR-005, FR-006, FR-007, FR-008, FR-033, FR-046, FR-048, FR-050, NFR-006, NFR-011, NFR-021, NFR-049, NFR-051](../requirements.md)

## Preconditions

- The administrator is signed in (see UC-006).
- The administrator has the administrator role.

## Main Success Scenario

1. The administrator opens the event list and chooses to add a new event.
2. The system presents an empty event form with today's date pre-filled as the display date.
3. The administrator enters the title, the date text as visitors read it, the location, the display date and a formatted description, and optionally a short name for the event address, the First Day and Last Day of the event and up to 5 Attachments.
4. The administrator submits the form.
5. The system confirms that the submission comes from a form it handed out to the browser the administrator works in.
6. The system derives a short name from the title if none was entered.
7. The system checks that all mandatory information is present, that the short name is not already used by another event, and that the First Day and Last Day are either both given or both left empty, with the Last Day not before the First Day, and that every Attachment is acceptable (BR-013).
8. The system reduces the formatted description to the formatting it permits, discarding anything else.
9. The system records the event with its Attachments and returns the administrator to the event list.

## Alternative Flows

### A1: Change an existing event

**Trigger:** The administrator chooses to edit an event instead of adding one (step 1)
**Flow:**

1. The system presents the form filled with the current values of that event, including its Attachments.
2. The administrator changes the values, removes Attachments, adds new ones within the limit of BR-013 and submits the form.
3. The system validates the entry as in steps 5 to 8 and records the changed event.
4. Use case ends.

### A2: Incomplete or invalid entry

**Trigger:** A mandatory value is missing, a value is too long, the short name is already used by another event, or the First Day and Last Day are incomplete, unreadable or in the wrong order (step 7)
**Flow:**

1. The system rejects the entry, keeps the values the administrator typed and marks the fields that need correction.
2. Use case continues at step 3.

### A3: Remove an event

**Trigger:** The administrator chooses to delete an event (step 1)
**Flow:**

1. The system presents the event and asks the administrator to confirm the removal on a confirmation form.
2. The administrator confirms by submitting that form.
3. The system confirms that the confirmation comes from a form it handed out to the browser the administrator works in.
4. The system removes the event together with its Attachments and returns to the event list.
5. Use case ends.

### A4: Removal not confirmed

**Trigger:** The administrator chose to delete (A3) but leaves the confirmation page without confirming (step 1)
**Flow:**

1. The event remains unchanged.
2. Use case ends.

### A5: Event no longer exists

**Trigger:** The administrator opens the edit or delete page of an event, or submits a change or removal of an event, that has meanwhile been removed (step 1)
**Flow:**

1. The system informs the administrator that the requested event does not exist.
2. Use case ends.

### A6: Event cannot be stored

**Trigger:** The event cannot be recorded (step 9)
**Flow:**

1. The system discards the incomplete change so that the previous state is preserved.
2. The system presents the form again with the entered values.
3. Use case continues at step 3.

### A7: Submission does not come from the system's own form

**Trigger:** A change arrives that the system cannot trace back to a form it handed out to this browser (step 5)
**Flow:**

1. The system refuses the change without inspecting the submitted values.
2. Use case ends.

### A8: Event cannot be removed

**Trigger:** The removal the administrator confirmed in A3 cannot be completed (step 1)
**Flow:**

1. The system discards the incomplete removal so that the event is preserved.
2. The system presents the confirmation page again and informs the administrator that the event could not be removed.
3. Use case ends.

### A9: Display date has passed

**Trigger:** The display date of the recorded event lies before today (step 9)
**Flow:**

1. The system records the event as in step 9, but the event does not appear in the public event list (UC-001 BR-001); it stays reachable under its Public Address.
2. Use case ends.

### A10: Attachment not acceptable

**Trigger:** An Attachment is not a PDF or JPEG file, its content does not match its type, it is larger than 20 MB, or the event would hold more than 5 Attachments (step 7)
**Flow:**

1. The system rejects the whole entry, stores nothing of it, names the file that is not acceptable and the reason, and keeps the values the administrator typed.
2. The administrator selects the Attachments again; the system cannot keep a selection of files.
3. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The event is added, changed or removed, together with the Attachments the administrator added or removed, and the public event list reflects the change immediately; an event whose display date has passed is stored but not listed (UC-001 BR-001).

### Failure Postconditions

- No event is added, changed or removed; the stored data is exactly as it was before the attempt. No address delivers a file left over from the attempt to a visitor, and the platform removes it at its next start or at the next change of that event.

## Business Rules

### BR-001: Event maintenance is restricted to administrators

Only a signed-in administrator may add, change or remove events. Visitors can only read them.

### BR-002: Mandatory event information

Title, short name, date text, location, display date and description must all be present for an event to be stored.

### BR-003: Length limits for event information

Title, short name, date text and location are limited to 255 characters each; the description is limited to 65535 characters.

### BR-004: Short names are unique

No two events may share the same short name, because the short name forms the public address of the event.

### BR-005: Short names are derived from the title

If the administrator does not supply a short name, the system derives one from the title. If that name is already taken, a counter is appended until the name is free.

### BR-006: Derived short names are shortened

A short name derived from the title is truncated to at most 252 characters before uniqueness is established.

### BR-007: Removal must be confirmed

An event is only removed after the administrator has explicitly confirmed the removal on a separate page.

### BR-008: An invalid display date is ignored

If the supplied display date cannot be read as a date, the previously stored display date is kept; for a new event this means the entry is rejected as incomplete.

### BR-009: Changes are accepted only from the system's own forms

Every addition, change and removal must be traceable to a form the system handed out to the same browser, and must be submitted as a form rather than by following a link. A request that merely carries a valid session, without that origin, is refused. This prevents a foreign website from performing changes in the name of an administrator who happens to be signed in.

### BR-010: Descriptions keep only permitted formatting

Before a description is stored, it is reduced to the formatting the platform permits — text emphasis, headings, lists, tables, links, images and colours. Everything else, in particular anything that could run as a program in a visitor's browser, is discarded. The reduction happens when the system receives the description; what the editor in the browser allows is a convenience for the administrator, not the boundary that is relied upon.

### BR-011: A Short Name stays until the administrator changes it

Changing the title of an existing event does not change its Short Name, so a link to the event that visitors have already passed on keeps working. Only an administrator who edits the Short Name itself changes the Public Address — the previous address then no longer leads to the event. An administrator who empties the Short Name while editing changes it, too: the system derives a new one from the title as in BR-005, and the previous address no longer leads to the event.

### BR-012: First Day and Last Day are optional, but only together

An event may be recorded without a First Day and Last Day; it then offers no Calendar Entry (UC-012 BR-001). When the administrator gives one of the two, the other must be given as well, and the Last Day must not lie before the First Day; an event of a single day has the same date in both. A value that cannot be read as a date rejects the entry, it is not ignored as the display date is (BR-008). First Day and Last Day are not compared with the display date or the date text, and may lie in the past. An administrator who empties both while editing removes the event's period, and with it the offer of the Calendar Entry.

### BR-013: Limits of Attachments

An event has at most 5 Attachments, each at most 20 MB (20 971 520 bytes). Only PDF and JPEG files are accepted: the file name ends in `.pdf`, `.jpg` or `.jpeg`, and the start of the content matches the type, so that a file of another type renamed to one of these names is rejected (NFR-049). An Attachment that violates one of these limits is never stored, not even partly. Attachments that are already stored count towards the 5.

### BR-014: Attachments are kept, removed or added in the form

An Attachment that the administrator does not remove stays unchanged when the event is changed. A removed Attachment is no longer offered to visitors as soon as the change is recorded. An Attachment is shown to visitors in the order in which it was added (UC-014), under its file name as reduced by the following rule. The file extension is checked on the name as the administrator's device supplied it (BR-013), before the name is reduced. The reduction transliterates umlauts and accents (ä to ae, é to e), replaces every other character apart from the letters a–z in either case, digits, dot and hyphen by an underscore, keeps the case of the letters before the extension and writes the extension in lower case. A name in which no letter and no digit is left before the extension becomes `anhang`, so that `Flyer Sommer.PDF` is shown as `Flyer_Sommer.pdf`, `äöü.PDF` as `aeoeue.pdf` and `***.pdf` as `anhang.pdf`. Two Attachments may carry the same name. Removing an event removes its Attachments with it; no Attachment outlives its event, and none is stored without its file (NFR-051).

### BR-015: A change of Attachments is a change of the event

Adding or removing an Attachment moves the event's Last Change as any other change does (FR-048), so that the News Feed lists the event as updated.
