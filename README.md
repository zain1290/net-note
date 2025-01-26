# NetNote Team 14

To run NetNote from the command line, you either need to have [Maven](https://maven.apache.org/install.html) installed on your local system (`mvn`) or you need to use the Maven wrapper (`mvnw`). You can then execute

	mvn clean install

to package and install the artifacts for the three subprojects. Afterwards, you can run ...

	cd server
	mvn spring-boot:run

to start the server or ...

	cd client
	mvn javafx:run

to run the client. Please note that unlike the template project, a client can be started without a running server.

## Getting started using NetNote

When starting up NetNote, you can't do a lot if you're not connected to a server. Connecting to a server can be done by clicking the `Edit Collections` option in the `Collections` dropdown. 

There, you can connect to a server by adding a collection from on that server. If you're running a server on your local machine, you can connect like this:

`Title (Local name): Any Title`<br>
`Server: http://localhost:8080/` (Don't forget the slash at the end!)<br>
`Collection (Server name): any-collection`

In this way, you can connect to any server running NetNote.

## User Interface

The UI is very similar to the UI given in the Backlog, so if there's any confusion as to where a feature can be found, consult the backlog.

## Keyboard Shortcuts and Navigation
Here is a list of how to use our NetNote application without a mouse:

* Shortcuts
    * `Ctrl + N` - Open Add Note
    * `Ctrl + E` - Open Edit Collection
    * `Ctrl + O` - Add Files
    * `Alt + C` - Open Collection Choices
    * `Alt + V` - Open Collection View Choices
    * `Alt + L` - Open Language Choices
    * `[digit]` - In Language Choice Element, selects the option `[digit]` in the list. 
    * `esc` - `Homescreen:` If any dropdowns are open, close it. Otherwise, enter the search bar. `Add Note:` Cancel the creation of a new note. `Edit Collections:` Exits the Edit Collections window.
    * `delete` - Deletes the selected Note
    * `enter` - `Homescreen:` chooses a Collection Choice or Collection View Choice. `Add Note:` Attempts to save the new note. `Edit Collections:` Exits the Edit Collections window.
    * `[up/down-arrow]` - When focused on a table, cycle through the options.
* Tab Order (`tab` and `shift+tab` can be used to traverse elements in forward/backward direction):
    * `Homscreen:` Search Bar -\> Collection View -\> Language Choice -\> Note Column (by default starts here) -\> Save Note -\> Refresh -\> Delete -\> Add -\> Note Name -\> Note Collection Choice -\> Note Content (Tab order breaks here) -\> Add Files
    * `Edit Collections:` Table (by default starts here) -\> Delete -\> Add -\> 3 Fields of the scene (title, server, server name) -\> 3 Buttons (Make Default, Save, Exit)
    * `Add Note:` Name field -\> Cancel -\> OK.
Shorcut for language choice is mandatory to use, not optional. 

## Implemented extensions

These are the implemented features as described in the backlog (beyond the basic requirements) for our NetNote application:
- Multi-Collection
- Multiple Servers
- Embedded Files
- Live Language Switch

## Implemented HCI features

These are the implemented HCI features as described in the `Usability/Accessibility (Human-Computer Interaction)` document:
- Color Contrast
- Keyboard Shortcuts
- Multi-modal Visualization
- Logical Navigation
- Keyboard Navigation
- Error Messages
- Interactive Feedback
- Confirmation for Key Actions

## Embedded Files storage
These are the current settings for the embedded files storage which can be found in the `application.properties` file in the `server` directory:
- File size limit is set to 100MB. To modify size limit change the value of `spring.servlet.multipart.max-file-size` and `spring.servlet.multipart.max-request-size` in `application.properties`
- Current upload directory is set to `/src/main/resources/upload`. To change the upload directory, change the value of `upload-dir` in `application.properties`