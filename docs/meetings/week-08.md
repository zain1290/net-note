| Key          | Value                                                 |
|--------------|-------------------------------------------------------|
| Date         | 15 January 2025                                       |
| Time         | Starting 14:45                                        |
| Location     | Drebbelweg PC Hall 1                                  |
| Chair        | Zain Qureshi                                          |
| Minute Taker | Marko Jevtić                                          |
| Attendees    | Fiodar Prystauka<br/>Yixiang Cai Zhou<br/>Flint Broer |

Items in **bold** are meeting notes, added after the meeting.

Agenda Items :
- Opening by chair (1 min )
- Stand-Up : How is everyone doing ? (3 min)
- Approval of the agenda - Does anyone have any additions ? (2 min)
  - **Addition by Flint: discuss separation of UI logic and business logic**
- **Announcements by the TA (5 min )**
  - We were graded very leniently
  - We need to do much more ("quadruple the work")
  - Focus on the basic requirements
    - The basic product needs to be near-perfect
  - Responsibilities should be split equally
  - Don't forget the buddycheck.

- Presentation of current project: (10 min)
    - Working Collections
    - Live Language Switch
    - **Nothing was presented**

- Issues to address: (10 min)
  - How does line count work per person
    - **Question was asked, no answer was given**
  - Teammate 'Klaus' has left us
    - How will this affect us?
    - **He probably wasn't doing anything, so this makes no difference**
  - Who doesn't have 100 line of code in client/server
    - **This point was not mentioned during the meeting**

- Project Planning (12 min)
    - Update on Embedded files (Klaus was doing it)
      - **We are dropping embedded files until the basic product works**
    - Will we be doing Interconnected content 
      - **This point was not mentioned**

- Question round : (2 min)
  - **Does anyone have anything to add before the meeting closes ?**
    - The arabic language might not have been properly implemented
      - Not a "true" right-to-left flow
    - Fiodar started on fixing the mess that is the client-side backend.
    - Issue: editing the name of a note causes issues when autosaving.
      - Possible solution: Make name changes a popup.
      - Possible solution: Revert to last autosave if a name is already in use.
      - Possible solution: Save on clicking away from the text field.
      - Decision: Make name changes a popup.
    - We should fix the program not working without a proper database.
    - We should test whether the program works with multiple servers.
    - Fiodar will be mentally absent on the last friday.
    - The TA's version did not work because of starting without
      any collections in the database.
      - Creating a new note causes the old one to be deleted.
    - How to split UI and logic?
      - All manipulation in the backend, CSS in the backend, listeners in the backend.
    - TA still has the CSS error.