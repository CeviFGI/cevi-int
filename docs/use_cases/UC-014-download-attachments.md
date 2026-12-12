# Use Case: Download Attachments

## Overview

**Use Case ID:** UC-014
**Use Case Name:** Download Attachments
**Primary Actor:** Besucher
**Goal:** A visitor reads the flyer, programme or picture that the administrators attached to an event or a voluntary service offer, so that they have the details the announcement refers to without searching for them elsewhere.
**Trigger:** The visitor opens the Event Page of an event or the Offer Page of an offer.
**Status:** Approved

**Requirements:** [FR-051, NFR-042, NFR-050, C-021](../requirements.md)
**Layers:** UI

## Preconditions

- The event has its Event Page (UC-001, step 5) or the voluntary service offer has its Offer Page (UC-003).

## Main Success Scenario

1. The system shows the Attachments of the event or offer below its Description, each with its file name and its size, in the order in which the administrator added them.
2. The visitor chooses an Attachment.
3. The system delivers the file.
4. The visitor reads the Attachment in their browser or saves it.

## Alternative Flows

### A1: The entry has no Attachments

**Trigger:** The event or offer has no Attachments (step 1)
**Flow:**

1. The system presents the page without a list of Attachments; everything else on the page reads as before.
2. Use case ends.

### A2: The Attachment no longer exists

**Trigger:** The visitor chooses an Attachment that the administrator has meanwhile removed, or whose event or offer has been removed (step 3)
**Flow:**

1. The system delivers no file and presents the Not-Found Page with the way back to the Event List or Offer List.
2. Use case ends.

### A3: The file cannot be delivered

**Trigger:** The Attachment still exists, but its file cannot be delivered (step 3)
**Flow:**

1. The system delivers no file, tells the visitor that the Attachment is not available at the moment and offers the way back to the Event Page or Offer Page.
2. Use case ends.

## Postconditions

### Success Postconditions

- The visitor has the Attachment in the form in which the administrator added it.
- No data is stored or changed on the platform.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Attachments are public and need no sign-in or script

Every Attachment of an event or offer that a visitor can reach is available to every visitor without signing in. The list and the download are plain links that work without script (C-021). No request is issued to another host (NFR-042).

### BR-002: The file is delivered as what it was verified to be

The file is delivered as PDF or as JPEG according to the type verified when it was added (NFR-050), never according to its name or what the file itself claims. It is shown in the visitor's browser where the browser can display it; the visitor can still save it. The name offered for saving is the reduced name of UC-002 BR-014.

### BR-003: An Attachment is addressed without revealing where it is kept

The address of an Attachment holds the number the platform gave the Attachment and nothing else: neither the Short Name of the event or offer, nor a file name, nor a place in the file system of the platform (NFR-050). The address therefore survives a change of the Short Name (UC-002 BR-011, UC-004 BR-008) and stops working only when the Attachment or its event or offer is removed (A2). No request can reach any other file through it.

### BR-004: Size is shown readably

One KB is 1 024 bytes and one MB is 1 024 KB, the same base as the limit of 20 MB (UC-002 BR-013). A size below 1 MB is shown in whole KB, rounded up, and from 1 MB on in MB with one decimal place and a point as decimal separator (de-CH), for example `340 KB` and `2.4 MB`. A size that would round up to `1024 KB` is shown as `1.0 MB`.
