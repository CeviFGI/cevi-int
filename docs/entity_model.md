# Entity Model

## Entity Relationship Diagram

```mermaid
erDiagram
    EVENT { }
    VOLUNTARY_SERVICE { }
    CONTACT_FORM_ENTRY { }
    USER { }
    ATTACHMENT { }
```

The schema contains no foreign keys and no associations: every entity stands on its own.
Events, voluntary service offers, contact messages and user accounts are
maintained independently of each other. An attachment names its event or offer by type and id, without
a database foreign key, and is removed by the application together with its owner.

### EVENT

An international Cevi event that visitors can attend, announced on the public event list.

| Attribute   | Description                                                        | Data Type | Length/Precision | Validation Rules      |
|-------------|--------------------------------------------------------------------|-----------|------------------|-----------------------|
| id          | Unique identifier                                                  | Long      | 19               | Primary Key, Sequence |
| title       | Name of the event as shown to visitors                             | String    | 255              | Not Null              |
| slug        | Short readable name forming the public address of the event        | String    | 255              | Not Null, Unique      |
| date        | Date of the event as free text, as it should be read by visitors   | String    | 255              | Not Null              |
| location    | Place or country where the event takes place                       | String    | 255              | Not Null              |
| displayDate | Date until which the event stays in the list of upcoming events    | Date      | -                | Not Null              |
| firstDay    | Day on which the event begins, the start of its Calendar Entry     | Date      | -                | Optional              |
| lastDay     | Day on which the event ends, the last day of its Calendar Entry    | Date      | -                | Optional              |
| description | Formatted description with costs, programme and further links      | String    | 65535            | Not Null              |
| created     | Moment the event was first recorded                                | DateTime  | -                | Not Null              |
| lastChange  | Moment the event was last created or changed, its Last Change      | DateTime  | -                | Not Null              |

The event carries up to four dates on purpose: `date` is the human-readable period shown to
visitors ("15. - 24. Oktober 2023"), `displayDate` is the single date the system compares against
today to decide whether the event is still upcoming, and `firstDay` and `lastDay` are the calendar
period the Calendar Entry is built from (FR-046, FR-047). None is derived from another: the
Display Date may lie on the first day, the last day or the close of registration, and the Date Text
is never read by the system. An event recorded before 2026-11-08 has neither
`firstDay` nor `lastDay` and stays valid.

#### Constraints

- `firstDay` and `lastDay` are either both present or both empty; an event of a single day has the
  same value in both.
- `lastDay` does not lie before `firstDay`.
- When the administrator supplies no `slug`, it is derived from `title` (FR-007) and then consists
  only of lowercase letters `a`–`z`, digits and single hyphens, neither starting nor ending with a
  hyphen. A `slug` the administrator supplies is stored as entered and only checked for uniqueness
  and length (UC-002 step 7).
- `description` holds HTML that is rendered unescaped on the public pages. It is therefore stored
  already reduced to the allow-list documented in [Rich Text Allow-List](#rich-text-allow-list);
  the stored value, not the submitted one, is the authority. The length limit applies after that
  reduction.
- `created` and `lastChange` are set by the system, never entered by the administrator. Both
  receive the moment of creation; `lastChange` moves on every save that changes at least one other
  attribute, while `created` never changes. A save that changes nothing leaves both as they are.
- `lastChange` never lies before `created`; the event counts as updated in the News Feed exactly
  when `lastChange` lies after `created` (FR-048).
- An event recorded before the News Feed existed receives the moment of the migration that
  introduced both attributes, in both of them.

### VOLUNTARY_SERVICE

A voluntary service opportunity abroad that an organisation offers and that the working group recommends.

| Attribute        | Description                                                  | Data Type | Length/Precision | Validation Rules      |
|------------------|--------------------------------------------------------------|-----------|------------------|-----------------------|
| id               | Unique identifier                                            | Long      | 19               | Primary Key, Sequence |
| slug             | Short readable name forming the public address of the offer  | String    | 255              | Not Null, Unique      |
| organization     | Organisation running the voluntary service                   | String    | 255              | Not Null              |
| organizationLink | Address of the organisation's own website                    | String    | 255              | Not Null, Format: URL |
| location         | Country or region of the assignment                          | String    | 255              | Not Null              |
| description      | Formatted description with duration and further links        | String    | 65535            | Not Null              |
| created          | Moment the offer was first recorded                          | DateTime  | -                | Not Null              |
| lastChange       | Moment the offer was last created or changed, its Last Change | DateTime  | -                | Not Null              |

The database stores the text columns as unbounded text; the lengths above are the limits the
application enforces before storing, not constraints the schema declares today. `slug` is new
since 2026-11-07 (FR-043, FR-044): an offer has no title, so its public address is
built from a short name of its own, unique among the offers. It does not have to differ from the
`slug` of an event, because offer pages and event pages live under different address prefixes.

#### Constraints

- `slug` follows the same rules as `EVENT.slug`; when the administrator supplies none it is
  derived from `organization` followed by `location` (FR-044), and a clash with an existing offer
  is resolved by appending a number (UC-004 BR-007, UC-004 BR-009).
- An offer recorded before `slug` existed receives one, derived the same way, when the schema is
  migrated, so that no row is left without a public address.
- `organizationLink` must start with `http://` or `https://`, so that the value can never turn into
  a script-executing link once the field is rendered as a hyperlink.
- `description` is subject to the same [Rich Text Allow-List](#rich-text-allow-list) as
  `EVENT.description`.
- `created` and `lastChange` follow the same rules as `EVENT.created` and `EVENT.lastChange`.

### ATTACHMENT

A PDF or JPEG file that an administrator attached to an event or a voluntary service offer and that visitors download from its page.

| Attribute   | Description                                                                       | Data Type | Length/Precision | Validation Rules                                  |
|-------------|-----------------------------------------------------------------------------------|-----------|------------------|---------------------------------------------------|
| id          | Unique identifier                                                                 | Long      | 19               | Primary Key, Sequence                             |
| ownerType   | Kind of entry the attachment belongs to                                           | String    | 20               | Not Null, Values: EVENT, VOLUNTARY_SERVICE        |
| ownerId     | Id of the event or voluntary service offer the attachment belongs to              | Long      | 19               | Not Null                                          |
| fileName    | Name of the file as shown to visitors, reduced as UC-002 BR-014 says | String | 255 | Not Null                                          |
| contentType | Type of the content, verified against the leading bytes of the file               | String    | 20               | Not Null, Values: application/pdf, image/jpeg     |
| size        | Size of the file in bytes                                                         | Long      | 19               | Not Null, Min: 1, Max: 20971520                   |
| storageKey  | Random name of the file below the attachment directory, never derived from the uploaded name | String | 36 | Not Null, Unique                                  |
| position    | Order in which the attachments of one entry are shown, starting at 1              | Integer   | 10               | Not Null, Min: 1, Max: 5                          |
| created     | Moment the attachment was added                                                   | DateTime  | -                | Not Null                                          |

The content is not a column: it is the file `attachments/<storageKey>` next to the database file (ADR-012).

#### Constraints

- An event or an offer has at most 5 attachments (`ownerType`, `ownerId`); `position` is unique within them (`ownerType`, `ownerId`, `position` are unique together).
- `fileName` ends in `.pdf`, `.jpg` or `.jpeg` and matches `contentType`; the leading bytes of the file are `%PDF-` for `application/pdf` and `FF D8 FF` for `image/jpeg` (NFR-049).
- Removing an event or an offer removes its attachments, rows and files (NFR-051); no attachment row exists without its file.
- Adding, replacing or removing an attachment moves the `lastChange` of its owner (FR-048).

### CONTACT_FORM_ENTRY

A message a visitor sent to the international working group through the contact form.

| Attribute | Description                                       | Data Type | Length/Precision | Validation Rules      |
|-----------|---------------------------------------------------|-----------|------------------|-----------------------|
| id        | Unique identifier                                 | Long      | 19               | Primary Key, Sequence |
| message   | Free-text message written by the visitor          | String    | 5000             | Not Null              |

The message is deliberately the only stored attribute: no sender data is requested, so a visitor
who wants a reply includes their contact details in the message text itself.

#### Constraints

- The 5 000 character limit of `message` is validated before storage. It exists because the
  endpoint is anonymous: without it, a single request may write up to the HTTP body limit (10 MB)
  into the database file, and the file shares a filesystem with the host.

### USER

An account that may sign in and maintain the published content.

| Attribute | Description                                    | Data Type | Length/Precision | Validation Rules       |
|-----------|------------------------------------------------|-----------|------------------|------------------------|
| id        | Unique identifier                              | Long      | 19               | Primary Key, Sequence  |
| username  | Name the account signs in with                 | String    | 255              | Not Null, Unique       |
| password  | Password stored in irreversible form           | String    | 255              | Not Null               |
| role      | Role granted to the account                    | String    | 255              | Not Null, Values: admin |

The schema for this table still allows empty and duplicate user names; the rules above are the
ones the sign-in mechanism relies on and should be made explicit in the schema.

#### Constraints

- `password` holds a bcrypt hash and never a readable password. The hash is treated as a secret in
  its own right: no rendering, logging or `toString()` of the entity may reproduce it.

## Rich Text Allow-List

`EVENT.description` and `VOLUNTARY_SERVICE.description` are the only attributes rendered to visitors
without HTML escaping. Before either is stored, the submitted markup is reduced to this allow-list;
anything else is dropped.

| Group      | Allowed                                                                                          |
|------------|--------------------------------------------------------------------------------------------------|
| Structure  | `p`, `br`, `hr`, `div`, `span`, `blockquote`, `pre`, `h1`–`h6`                                     |
| Emphasis   | `b`, `strong`, `i`, `em`, `u`, `s`, `strike`, `sub`, `sup`, `code`, `font` (`color`, `face`, `size`) |
| Lists      | `ul`, `ol`, `li`                                                                                  |
| Tables     | `table`, `thead`, `tbody`, `tfoot`, `tr`, `th`, `td`, `caption` (`colspan`, `rowspan`)             |
| Links      | `a` with `href`, `title`, `target`                                                                |
| Images     | `img` with `src`, `alt`, `title`, `width`, `height`                                               |
| Styling    | `style` attributes, reduced to a safe set of CSS properties                                       |

`a href` accepts `http`, `https` and `mailto` only. `img src` accepts `http`,
`https` and `data:image/…` — the latter because the editor embeds pasted pictures inline. Every
event handler attribute (`onclick`, `onerror`, …), `script`, `iframe`, `object`, `embed`, `form` and
every other URL scheme is removed. The reduction happens server-side: the editor's own filtering is
a convenience, not a boundary.
