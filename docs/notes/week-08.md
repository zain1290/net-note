# Week 8 notes

---

### Standup:

- No decisions were made here

### Additions to the agenda

- Flint wants to discuss splitting the UI logic from business logic

### TA announcements

- Many groups are doing poorly.
- We were graded very leniently
- We need to do much more ("quadruple the work")
- Focus on the basic requirements
  - They really need to be perfect
- Most confusing app out of the four groups
- Realize this, **split responsibilities equally**, and begin working.
- Don't forget the buddycheck.

### Presentation of current project

- Nothing was presented, since very little progress was made.

### Issues to address

- _How does line count work per person_
  - Question has been asked, no answer yet.
- _Klaus left us_
  - Tragic.
- _Who doesn't have 100 lines in client/server?_
  - eagnd

### Project planning

- _What happens to embedded files? (Klaus' task)_
  - We are dropping them for now, until the rest of the project works again.

### Question round

(should the merger of meeting notes and agenda be per section)

- Q1
  - A1

### Other

- The arabic language might not have been properly implemented
  - Not a "true" right-to-left flow
- Fiodar started on fixing the mess that is the client-side backend.
- Issue: editing the name of a note causes issues when autosaving.
  - Solution: Make name changes a popup.
  - Solution: Revert to last autosave if a name is already in use.
  - Solution: Save on clicking away from the text field.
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