| Key          | Value                                                                    |
|--------------|--------------------------------------------------------------------------|
| Date         | 8 January 2025                                                           |
| Time         | Starting 14:45                                                           |
| Location     | Drebbelweg PC Hall 1                                                     |
| Chair        | Flint Broer                                                              |
| Minute Taker | Zain Qureshi                                                             |
| Attendees    | Marko Jevtić<br/>Fiodar Prystauka<br/>Yixiang Cai Zhou<br/>Klaus Preining|


Agenda Items :
- Opening by chair (1 min )
- Stand-Up : How is everyone doing ? (3 min)
- Approval of the agenda - Does anyone have any additions ? (2 min )
- Announcements by the TA (5 min )

- Presentation of current project: (10 min )
  - Working Collections
  - Live Language Switch

- Going over formative feedback - Who has read it? (8 min)
  - Dependency Injection: Good
    > Though you are using DI correctly in the server, the client is following the wanted principles while making faulty use of the frameworks. Specifically, you should have no spring imports in your client!! The framework used in your client is different, spring annotations do nothing to your current code. 
  - Server implementation: Good
    > To get Excellent you need to separate business logic from your controllers and use the proper Spring annotations indicated in the rubric.
  - Client implementation: Sufficient
    > Though you are separating the server communication from business logic and UI-related code (and good job on that!!), you are again using spring annotations!! Please fix. 
  - Key take-aways: 
    > Remove spring imports and annotations from client side, they do nothing.

    > Splitting logic from UI controllers. (My interpretation: No fields in a controller except the UI elements, so no `currentNote` in `OverviewCtrl`, and do operations on those fields in another java file where said fields will be moved to.)

- Project Planning (12 min)
  - What do we still have to do?
  - What would we still like to do? Keep in mind:

| Key                              | Value      |
|----------------------------------|------------|
| Tasks & Planning                 | 25%        |
| Code contribution & Code reviews | 25%        |
| Implemented Features             | 25%        |
| Technology                       | 15%        |
| Usability                        | 10%        |

- Feedback round : What went well and what can be improved next time ? (2 min )
- Question round : Does anyone have anything to add before the meeting closes ? (2 min )
  - Code distribution between server and client
  - Since previous agenda notes where not made in the agenda markdown files: change retrospectively?
