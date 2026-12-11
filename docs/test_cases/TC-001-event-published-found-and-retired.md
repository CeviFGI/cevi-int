# Test Case: Event Published, Found and Retired

## Overview

**ID:** TC-001  
**Goal:** An administrator publishes an event, a visitor finds it in the list, by search and in the News Feed, takes it into the calendar, and the administrator then retires it so that it disappears everywhere.  
**Priority:** Critical  
**Status:** Automated

## Roles

- Administrator (signs in, adds, changes and removes the event, signs out)
- Besucher (reads, searches, shares, takes the event into the calendar, follows the News Feed)

## Preconditions

- The application runs with its test profile; the account `admin` with the administrator role exists (created at start-up from the test-profile credentials, UC-006 BR-008).
- No event with the title `Weltlager Genf 2099` exists.
- The browser starts without a session.

## Flow

| Step | Name                     | Description                                                                                                  | Test Data                                                                                                                                              | Use Case                                                          |
|------|--------------------------|--------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------|
| 1    | Sign in                  | The administrator opens the sign-in page, enters the credentials and submits; the start page shows the maintenance links. | User name `admin`, password `admin`                                                                                                                    | [UC-006](../use_cases/UC-006-sign-in-as-administrator.md)         |
| 2    | Add event                | The administrator opens the event list, chooses to add an event, fills in the form and submits; the event list shows the new event. | Title `Weltlager Genf 2099`, date text `1.–8. Juli 2099`, location `Genf`, display date `2099-07-08`, short name empty, First Day `2099-07-01`, Last Day `2099-07-08`, description `Ein Lager für alle Cevi-Gruppen.` | [UC-002](../use_cases/UC-002-manage-events.md)                    |
| 3    | Sign out                 | The administrator submits the sign-out form; the system confirms the sign-out and the maintenance links are gone. | -                                                                                                                                                      | [UC-006](../use_cases/UC-006-sign-in-as-administrator.md)         |
| 4    | Verify event listed      | The visitor opens the event list; `Weltlager Genf 2099` is listed with date text, location, excerpt and the time left, and without maintenance controls. | -                                                                                                                                                      | [UC-001](../use_cases/UC-001-browse-upcoming-events.md)           |
| 5    | Open event page          | The visitor selects the event; its page shows the complete description, the way to the contact form and the address derived from the title. | -                                                                                                                                                      | [UC-001](../use_cases/UC-001-browse-upcoming-events.md)           |
| 6    | Share event              | The visitor asks to share the event; the Share Dialog is offered with the title, the date text and the Public Address of the event; the Event Page stays as it was. | -                                                                                                                                                      | [UC-009](../use_cases/UC-009-share-an-event.md)                   |
| 7    | Take event into calendar | The visitor asks to take the event into the calendar; the delivered Calendar Entry is one all-day entry from 2099-07-01 to 2099-07-08 with the title, location, date text and Public Address. | -                                                                                                                                                      | [UC-012](../use_cases/UC-012-add-an-event-to-the-calendar.md)     |
| 8    | Search for event         | The visitor enters a search term on a public page and starts the search; the results page names one match in the group of events, with an excerpt around the term. | Search term `Cevi-Gruppen`                                                                                                                             | [UC-010](../use_cases/UC-010-search-events-and-offers.md)         |
| 9    | Open event from result   | The visitor picks the event on the results page and lands on its Event Page. | -                                                                                                                                                      | [UC-010](../use_cases/UC-010-search-events-and-offers.md)         |
| 10   | Verify feed item         | The visitor requests the News Feed; it holds a Feed Item for `Weltlager Genf 2099` that leads to its Event Page. | -                                                                                                                                                      | [UC-013](../use_cases/UC-013-subscribe-to-the-news-feed.md)       |
| 11   | Sign in again            | The administrator signs in again. | User name `admin`, password `admin`                                                                                                                    | [UC-006](../use_cases/UC-006-sign-in-as-administrator.md)         |
| 12   | Remove event             | The administrator chooses to delete the event, is shown the confirmation page and confirms; the event list no longer holds the event. | -                                                                                                                                                      | [UC-002](../use_cases/UC-002-manage-events.md)                    |
| 13   | Verify event gone        | The address of the event from step 5 reports that the page does not exist, with the way back to the event list. | Address from step 5                                                                                                                                    | [UC-001](../use_cases/UC-001-browse-upcoming-events.md)           |
| 14   | Verify event not found   | The search for the same term finds no event and says that nothing matched. | Search term `Cevi-Gruppen`                                                                                                                             | [UC-010](../use_cases/UC-010-search-events-and-offers.md)         |
| 15   | Verify feed item gone    | The News Feed holds no Feed Item for `Weltlager Genf 2099` any more. | -                                                                                                                                                      | [UC-013](../use_cases/UC-013-subscribe-to-the-news-feed.md)       |
| 16   | Sign out                 | The administrator signs out. | -                                                                                                                                                      | [UC-006](../use_cases/UC-006-sign-in-as-administrator.md)         |

## Validation

1. **Visibility follows the administrator**: from step 4 to step 11 the event is visible in the list, by its address, in the search and in the News Feed; after step 12 it is visible nowhere.
2. **No maintenance controls for visitors**: while signed out (steps 4–10) no edit or delete control appears on any page of the journey.
3. **Calendar Entry matches the event**: the period of the Calendar Entry equals the First Day and Last Day entered in step 2.
4. **Public Address is stable**: the address the visitor used in steps 5–9 is the one that reports "does not exist" in step 13.

## Postconditions

- The event `Weltlager Genf 2099` is removed; the journey leaves no event behind.
- The administrator session is ended.
- If the journey stops early, the event `Weltlager Genf 2099` must be removed by the cleanup.
