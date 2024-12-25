# Week 4 Meeting #

<h2>**Important**</h2>
- ***Friday is deadline for Buddy-check***

<h3>**Announcements by TA**</h3>
- KO criteria: everyone passed.
- This week's KO criteria is merged with next week.
- Next week we will get the formative feedback from TA (tasks and planning & code contribution).



<h3>**Questions for the TA**</h3>
- What counts as a markdown errors? Whatever cannot be rendered in markdown counts as an error. We just need to be able to display the errors to the users and tell them how to fix it.
- Code Review? Regular comments also count as code review.
- Do multiple people have same collections? Yes, because it doesn't say anything about access control to collections, so all people on a server have the same collections. 
- Is the server separate from collections? Each server has their own collections and a client can only connect to one server at a time.
- If we're done with a meeting before time? it doesn't matter much, just try to make the most out of it.

<h3>**Discussion**</h3>

<h4>*Sunday crunch:*</h4>
- Last week was an outlier. This time people can work more independently, because we have a solid foundation to work with. Start by making the fundamental things. 

<h4>*Gitlab Issues:*</h4>
- Having more issues gives a better overview, but it doesn't resolve dependencies. We can make better issues by being more mindful when making issues and using the build-in dependency function in gitlab.
- Time taken needs to included when closing issues.
- Create branches from issues in gitlab.
- If someone start working on an issue, make sure to state this to avoid multiple people working separately on the same issue.

<h4>*Collections*</h4>
- The collections will be a server side object with a list of note ids.
- The local config file will have the collectionName url which you can give whatever name you want.

<h4>*Auto saving:*</h4>
- The application saves every 5 seconds, even while typing. this makes the cursor go back to the start. This might be fixable by using multiple refresh functions.
- If it saves every 5 seconds, even when nothing happens, it will be computationally expensive. This can be fixed by first checking if something changed every 5 seconds before saving, or by making it save every 5 seconds, unless nothing happened in 5 seconds.

