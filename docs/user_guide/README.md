# Cevi International

User guide for the Cevi International platform: international Cevi Events, Voluntary Service Offers and the way to the International Working Group.

## Chapters

| Chapter | For whom |
|---------|----------|
| [Visitor](visitor.md) | Anyone reading the public pages without signing in: find Events and Voluntary Service Offers, search, share, take an Event into a calendar, subscribe to the News Feed and write to the International Working Group. |
| [Administrator](administrator.md) | Members of the International Working Group who sign in and maintain Events and Voluntary Service Offers. |
| [Operator](operator.md) | The person running the deployment who checks the application version and the Schema Version. |

## Terms

| Term | Definition |
|------|------------|
| Visitor | Anyone reading the public pages without signing in, typically a Cevi member aged 15–30 on a phone. Never holds a User Account. |
| Administrator | Member of the International Working Group who holds a User Account with the administrator role and maintains Events and Voluntary Service Offers. |
| Operator | Person running the deployment who checks application and schema version on the Version Page; inherits from the Administrator because that page requires an Administrator Session. |
| International Working Group | The volunteer body of Cevi Schweiz that runs the platform, publishes its content and receives Contact Messages. |
| Organisation | An outside body that runs a voluntary service or an exchange; the Visitor applies there directly, never through the platform. |
| Event | An international Cevi gathering announced on the platform, with title, Date Text, location, Display Date and Description, and optionally a First Day and a Last Day. Registration happens with the organiser, not here. |
| Upcoming Event | An Event whose Display Date is today or later; only Upcoming Events appear on the Event List. |
| Date Text | The free-text period of an Event as Visitors read it; never compared by the system. |
| Display Date | The single calendar date until which an Event stays on the Event List. |
| First Day, Last Day | The optional calendar dates on which an Event begins and ends; together they form the period of the Calendar Entry. |
| Calendar Entry | An iCalendar file delivered from an Event Page that holds the Event as one all-day entry from its First Day to its Last Day. |
| Short Name | The unique, readable identifier of an Event or a Voluntary Service Offer that forms its Public Address. |
| Public Address | The stable, shareable URL of a page, built from the Short Name, that still resolves months later as long as the Short Name is not changed. |
| Voluntary Service Offer | A voluntary service opportunity abroad that an Organisation runs and the International Working Group recommends. Short form: offer. |
| Organisation Link | The web address of the website of the Organisation behind a Voluntary Service Offer. |
| Description | The formatted text of an Event or offer, reduced to the Allow-List before it is stored. |
| Allow-List | The documented set of HTML tags, attributes and URL schemes a Description may keep. |
| Excerpt | At most 160 characters of a Description's visible text shown instead of the full text. |
| Last Change | The moment an Event or a Voluntary Service Offer was last created or changed by an Administrator; set by the system, never entered by hand. |
| Contact Form, Contact Message | The public form through which a Visitor writes to the International Working Group without a User Account, and the free text of at most 5 000 characters submitted through it. |
| Spam Protection Question | The visible arithmetic question on the Contact Form whose expected answer a submission must contain. |
| User Account | A stored identity with user name, password and role that may sign in; only Administrators have one. |
| Sign In, Sign Out | Proving identity with user name and password to open an Administrator Session, and ending it again. |
| Administrator Session | The verified session established by Sign In; it expires 30 minutes after the last request and unlocks the Maintenance Functions. |
| Maintenance Function, Maintenance Link | Any create, change or delete operation on Events or Voluntary Service Offers, and the link or button to it on a public page, shown only during an Administrator Session. |
| Confirmation Page | The separate page on which an Administrator confirms the deletion of an Event or offer. |
| Initial Administrator | The first User Account, created at start-up from a deployment secret when the user table is empty. |
| Start Page | The page at the top of the site that says in one screen what the platform offers and leads on to Events, Voluntary Service Offers and the International Working Group. |
| Event List, Event Page | The page that lists all Upcoming Events, and the own page of one Event under its Public Address. |
| Offer List, Offer Page | The page that lists all Voluntary Service Offers, and the own page of one offer under its Public Address. |
| Share Dialog | The operating system's own dialog for passing a link on to an app or contact, opened by the browser on request. |
| Search Term | The words a Visitor enters to search the Upcoming Events and Voluntary Service Offers; cut to 100 characters. |
| Search Results Page | The page that lists the Upcoming Events and Voluntary Service Offers matching a Search Term; its address carries the Search Term. |
| Live Results | The matches shown below the search field while the Visitor is still typing, where the browser runs scripts. |
| Information Page | A public page about the platform itself: the Working Group Presentation and the Data Protection Page. |
| Working Group Presentation | The Information Page that introduces the International Working Group and groups its external sources by channel. |
| Data Protection Page | The Information Page explaining how personal data is handled; reachable from every page. |
| Version Page | The page naming the application version and the Schema Version; requires an Administrator Session. |
| Schema Version | The version of the last migration applied to the database, shown on the Version Page. |
| Not-Found Page | The explanatory page with a way back that answers an unknown address. |
| News Feed, Feed Item | The RSS 2.0 document under its own Public Address that lists the Voluntary Service Offers and Upcoming Events, and one entry of it. |
