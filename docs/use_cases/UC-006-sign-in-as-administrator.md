# Use Case: Sign In as Administrator

## Overview

**Use Case ID:** UC-006
**Use Case Name:** Sign In as Administrator
**Primary Actor:** Administrator
**Goal:** An administrator identifies themselves so that the maintenance functions for events and voluntary service offers become available, and gives up that access again when finished.
**Status:** Approved

**Requirements:** [FR-019, FR-020, FR-021, FR-031](../requirements.md)

## Preconditions

- A user account with the administrator role exists. On a system whose accounts are still empty,
  that account is created at start-up from the credentials the deployment supplies (see BR-008).

## Main Success Scenario

1. The administrator opens the sign-in page.
2. The system presents a form asking for user name and password.
3. The administrator enters their user name and password and submits the form.
4. The system verifies the credentials against the stored user accounts.
5. The system notes the successful attempt in its operating records.
6. The system establishes the session and sends the administrator to the start page.
7. The maintenance links for events and voluntary service offers are now visible to the administrator.

## Alternative Flows

### A1: Credentials not recognised

**Trigger:** The user name is unknown or the password does not match (step 4)
**Flow:**

1. The system notes the failed attempt in its operating records, together with the name that was tried and where the attempt came from, so that a series of attempts becomes visible to the operators.
2. The system presents an error page explaining that the sign-in failed, without revealing whether the name or the password was wrong.
3. Use case continues at step 1.

### A2: Already signed in

**Trigger:** The administrator opens the sign-in page or one of the general administration entries while a session is already established (step 1)
**Flow:**

1. The system sends the administrator to the start page without asking for credentials.
2. Use case ends.

### A3: Sign out

**Trigger:** The administrator chooses to sign out (step 7)
**Flow:**

1. The administrator submits the sign-out form shown in the navigation (see BR-009).
2. The system ends the session and confirms that the administrator is signed out.
3. Use case ends.

### A4: Sign out without an active session

**Trigger:** The sign-out form is submitted although the session has already ended (step 7)
**Flow:**

1. The system sends the visitor to the start page.
2. Use case ends.

### A5: Maintenance function opened without a session

**Trigger:** Instead of the sign-in page, someone who is not signed in opens a maintenance function or one of the general administration entries (step 1)
**Flow:**

1. The system sends them to the sign-in page.
2. Use case continues at step 2.

### A6: Session left unused for too long

**Trigger:** The administrator makes no request for longer than the permitted idle period after signing in (step 6)
**Flow:**

1. The session stops being accepted, and the next maintenance function the administrator opens leads to the sign-in page.
2. Use case continues at step 2.

## Postconditions

### Success Postconditions

- The administrator has an established session and the maintenance functions are accessible.
- After signing out, the session is ended and the maintenance functions are no longer accessible.

### Failure Postconditions

- No session is established and the maintenance functions stay inaccessible.

## Business Rules

### BR-001: Only accounts with the administrator role may maintain content

Access to the maintenance functions depends on the administrator role held by the account, not merely on being signed in.

### BR-002: Passwords are never stored readably

Passwords are stored only in an irreversible form, so a copy of the stored accounts does not reveal them.

### BR-003: Maintenance links are shown only to signed-in users

Edit and delete links on the public pages appear only for a visitor with an established session.

### BR-004: An established session survives page changes

Once signed in, the administrator stays signed in across pages until they sign out or the session expires.

### BR-005: Sign-in attempts are recorded

Every sign-in attempt is noted in the operating records with its outcome; a failed attempt is recorded prominently, with the name that was tried and where the attempt came from. Without this, a series of guessing attempts is indistinguishable from ordinary traffic.

### BR-006: A session expires when left unused

A session that has been unused for 30 minutes is no longer accepted. Once handed out, a session cannot be withdrawn by the platform before that, so the limited lifetime is what bounds the value of a session copied from the network.

### BR-007: The session is confined to encrypted transport and to this site

The session is handed to the browser in a way that keeps it out of unencrypted requests, out of reach of scripts running in the page, and out of requests that originate from another website.

### BR-008: The first administrator account comes from the deployment

Where no user account exists yet, the platform creates the first administrator account from credentials the deployment supplies. If a production deployment supplies none, the platform refuses to start rather than run without administration or with credentials that are publicly known. Demonstration accounts exist only outside production.

### BR-009: Signing out is accepted only from the system's own form

Signing out must be submitted through the sign-out form the system handed out to the same browser, not by following a link. Otherwise any other website could sign an administrator out merely by referring to the sign-out address.

### BR-010: The general administration entries lead to the right page

The platform offers two general administration entries that need no knowledge of the sign-in address — one under the sign-in area and one at the top level of the site. Both behave alike: they lead a visitor who is not signed in to the sign-in page and a signed-in administrator to the start page.

### BR-011: The sign-in page is reachable from every page without knowing its address

Every page offers an unobtrusive way to the sign-in page at its bottom edge, so an administrator does not have to know or guess an address. It is offered only to a visitor without an established session; a signed-in administrator sees the running application version there instead (UC-007 BR-005). It stays at the bottom edge and out of the navigation, so that it does not draw ordinary visitors away from the content.
