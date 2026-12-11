# Test Case: Voluntary Service Offer Published and Found

## Overview

**ID:** TC-002  
**Goal:** An administrator publishes a voluntary service offer, a visitor finds it in the offer list and by search, shares it and reaches the organisation, and the administrator then retires the offer so that it disappears everywhere.  
**Priority:** High  
**Status:** Automated

## Roles

- Administrator (signs in, adds, changes and removes the offer, signs out)
- Besucher (reads, searches, shares, follows the News Feed, goes to the organisation)

## Preconditions

- The application runs with its test profile; the account `admin` with the administrator role exists (UC-006 BR-008).
- No offer of the organisation `Zebra Hilfswerk` exists.
- The browser starts without a session.

## Flow

| Step | Name                    | Description                                                                                                   | Test Data                                                                                                                                  | Use Case                                                                  |
|------|-------------------------|---------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------|
| 1    | Sign in                 | The administrator signs in; the start page shows the maintenance links.                                       | User name `admin`, password `admin`                                                                                                        | [UC-006](../use_cases/UC-006-sign-in-as-administrator.md)                 |
| 2    | Add offer               | The administrator opens the offer list, chooses to add an offer, fills in the form and submits; the offer list shows the offer. | Organisation `Zebra Hilfswerk`, Organisation Link `https://example.org/zebra`, location `Nairobi`, Short Name empty, description `Mithilfe in einem Kinderprojekt.` | [UC-004](../use_cases/UC-004-manage-voluntary-service-offers.md)          |
| 3    | Change offer            | The administrator edits the offer, the form shows the current values including the Short Name, changes the location and submits. | Location `Mombasa`                                                                                                                         | [UC-004](../use_cases/UC-004-manage-voluntary-service-offers.md)          |
| 4    | Sign out                | The administrator signs out.                                                                                  | -                                                                                                                                          | [UC-006](../use_cases/UC-006-sign-in-as-administrator.md)                 |
| 5    | Verify offer listed     | The visitor opens the offer list; the offer is listed with Organisation `Zebra Hilfswerk`, location `Mombasa` and an excerpt, without maintenance controls. | -                                                                                                                                          | [UC-003](../use_cases/UC-003-browse-voluntary-service-offers.md)          |
| 6    | Open offer page         | The visitor selects the offer; the Offer Page shows Organisation, location, the complete description and a control to the organisation's website. | -                                                                                                                                          | [UC-003](../use_cases/UC-003-browse-voluntary-service-offers.md)          |
| 7    | Share offer             | The visitor asks to share the offer; the Share Dialog is offered with Organisation, location and Public Address; the Offer Page stays as it was. | -                                                                                                                                          | [UC-011](../use_cases/UC-011-share-a-voluntary-service-offer.md)          |
| 8    | Follow organisation link | The visitor follows the control to the organisation; the website opens separately and the Offer Page remains. | -                                                                                                                                          | [UC-003](../use_cases/UC-003-browse-voluntary-service-offers.md)          |
| 9    | Search for offer        | The visitor searches; the results page names one match in the group of offers. | Search term `Kinderprojekt`                                                                                                                | [UC-010](../use_cases/UC-010-search-events-and-offers.md)                 |
| 10   | Open offer from result  | The visitor picks the offer and lands on its Offer Page.                                                      | -                                                                                                                                          | [UC-010](../use_cases/UC-010-search-events-and-offers.md)                 |
| 11   | Verify feed item        | The News Feed holds a Feed Item for the offer leading to its Offer Page.                                      | -                                                                                                                                          | [UC-013](../use_cases/UC-013-subscribe-to-the-news-feed.md)               |
| 12   | Sign in again           | The administrator signs in again.                                                                             | User name `admin`, password `admin`                                                                                                        | [UC-006](../use_cases/UC-006-sign-in-as-administrator.md)                 |
| 13   | Remove offer            | The administrator deletes the offer and confirms on the confirmation page; the offer list no longer holds it. | -                                                                                                                                          | [UC-004](../use_cases/UC-004-manage-voluntary-service-offers.md)          |
| 14   | Verify offer gone       | The address of the offer from step 6 reports that the page does not exist; the search for `Kinderprojekt` finds nothing and the News Feed holds no Feed Item for it. | Address from step 6, search term `Kinderprojekt`                                                                                           | [UC-010](../use_cases/UC-010-search-events-and-offers.md)                 |
| 15   | Sign out                | The administrator signs out.                                                                                  | -                                                                                                                                          | [UC-006](../use_cases/UC-006-sign-in-as-administrator.md)                 |

## Validation

1. **Change is what visitors read**: the location shown in the list, on the Offer Page, in the search result and in the Feed Item is `Mombasa`, never `Nairobi`.
2. **Short Name survives the change**: the address of the offer is the same before and after step 3.
3. **Visibility follows the administrator**: after step 13 the offer is visible nowhere (list, address, search, News Feed).

## Postconditions

- The offer of `Zebra Hilfswerk` is removed; the journey leaves no offer behind.
- The administrator session is ended.
- If the journey stops early, the offer of `Zebra Hilfswerk` must be removed by the cleanup.
