# pronoun-mod
Server-side Minecraft mod that allows players to display their pronouns next to their username.

![Pronoun display in the tab list](images/tab-list-pronoun-mod.png)

## Commands
Pronoun Mod uses the `/pronouns` command for all player interaction.


### set

#### Anyhthing input method
```
pronouns set <pronouns>
```
Sets the executor's pronouns to be displayed. This is stored in the world data.

#### Subjective-objective input method
```
pronouns set <subjective> <objective>
```
Server operators may also configure the mod to use this input method. Sets the executor's pronouns to the subjecive and objective arguements, separated by a slash. Example: `pronouns set they them` -> `(they/them)`, Entries must be on a configured pronoun whitelist.

### clear
```
pronouns clear
```
Clears the executor's pronoun display.

### setother
```
pronouns setother <player> <pronouns>
```
Available to permission level 1 and above. Moderator tool to set any player's pronouns.

### clearother
```
pronouns clearother <player>
```
Available to permission level 1 and above. Moderator tool to clear any player's pronouns.

### show
```
pronouns show <tablist/chat/all>
```
Enables pronoun displays locally for the executor in the selected location.

### hide
```
pronouns hide <tablist/chat/all>
```
Disables pronoun displays locally for the executor in the selected location.

## Features
### Current
- Pronoun display in the tab menu
- Commands to manage pronoun display
- Moderator tools to manage any player's pronoun display
- Pronoun display in chat
- Player settings to locally disable certain pronoun displays


### Planned
- Server settings for the appearance of pronoun displays (component text server operators can set)
