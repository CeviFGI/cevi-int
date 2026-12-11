# Test Case: Visitor Discovers the Platform and Contacts the Working Group

## Overview

**ID:** TC-003  
**Goal:** A visitor arrives on the start page, finds an event and an offer, informs themselves about the working group and finally asks the working group a question, which is recorded and mailed.  
**Priority:** High  
**Status:** Automated

## Roles

- Besucher (arrives, browses, reads the site information, writes the message)
- Mail Service (receives the notification for the working group)

## Preconditions

- At least one upcoming event and one voluntary service offer exist, seeded by the demo data of the test profile (`DemoData`) or by the fixtures of the test.
- The mailer is mocked, so the notification can be inspected.
- The browser starts without a session.

## Flow

| Step | Name                    | Description                                                                                                    | Test Data                                                                  | Use Case                                                                  |
|------|-------------------------|----------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------|---------------------------------------------------------------------------|
| 1    | Open start page         | The visitor opens the start page; it states what the platform is, presents an extract of upcoming events and of offers and offers the way to the working group. | -                                                                          | [UC-008](../use_cases/UC-008-enter-the-platform.md)                       |
| 2    | Open event from start   | The visitor selects an event of the extract and lands on its Event Page.                                       | First event of the extract                                                 | [UC-001](../use_cases/UC-001-browse-upcoming-events.md)                   |
| 3    | Open offer list         | The visitor returns to the start page and opens the offer list; the offers are listed alphabetically by Organisation. | -                                                                          | [UC-003](../use_cases/UC-003-browse-voluntary-service-offers.md)          |
| 4    | Read working group page | The visitor opens the presentation of the working group from the navigation; the external sources are grouped by channel. | -                                                                          | [UC-007](../use_cases/UC-007-view-site-information.md)                    |
| 5    | Read data protection    | The visitor opens the data protection information.                                                             | -                                                                          | [UC-007](../use_cases/UC-007-view-site-information.md)                    |
| 6    | Open contact page       | The visitor returns to the Event Page of step 2 and follows its way to the contact form; the page shows the support offered, the message field and the security question. | -                                                                          | [UC-005](../use_cases/UC-005-contact-the-international-working-group.md)  |
| 7    | Send message            | The visitor writes the message, answers the security question and submits; the system confirms that the message has been sent. | Message `Gibt es noch Plätze für das Lager? Antwort an anna@example.org`, security question `20 + 30` answered `50` | [UC-005](../use_cases/UC-005-contact-the-international-working-group.md)  |
| 8    | Verify notification     | The working group's notification mail holds the message text.                                                  | -                                                                          | [UC-005](../use_cases/UC-005-contact-the-international-working-group.md)  |

## Validation

1. **Orientation within one screen**: the start page names the platform and the working group and leads to events, offers and contact without scrolling past the first screen's content.
2. **Contact leads from the event**: the contact page reached in step 6 is the one the Event Page offers (UC-001 BR-007).
3. **No sender details asked**: the contact form asks for no name, address or e-mail in a separate field.
4. **Message delivered once**: exactly one notification mail exists after step 7.

## Postconditions

- One contact message with the text of step 7 is recorded.
- One notification mail to the working group was sent (mock mailbox of the test run).
- No event or offer is created or changed.
