
CardChess/
│
├── .github/
│   └── copilot-instructions.md
│
├── docs/
│   └── uml/
│       ├── CardChess.puml
│       ├── ActionsAndGameControl.puml
│       ├── CardsUnitsAndEffects.puml
│       ├── CoreGameModel.puml
│       ├── GameStartupProcess.puml
│       ├── ViewAndUI.puml
│       ├── GameplayExecutionFlow.puml
│       └── StatusEffectLifecycle.puml
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── cardchess/
│   │   │           │
│   │   │           ├── Main.java
│   │   │           ├── GameDataManagementTool.java
│   │   │           │
│   │   │           ├── controller/
│   │   │           │   ├── GameController.java
│   │   │           │   └── GameStartupCoordinator.java
│   │   │           │
│   │   │           ├── view/
│   │   │           │   ├── GameLayout.java
│   │   │           │   ├── PlayerArea.java
│   │   │           │   ├── BoardView.java
│   │   │           │   ├── HandView.java
│   │   │           │   ├── PileView.java
│   │   │           │   ├── DrawPileView.java
│   │   │           │   ├── DiscardPileView.java
│   │   │           │   ├── CardView.java
│   │   │           │   └── StartupView.java
│   │   │           │
│   │   │           ├── model/
│   │   │           │   ├── GameState.java
│   │   │           │   ├── Player.java
│   │   │           │   ├── Board.java
│   │   │           │   ├── Position.java
│   │   │           │   │
│   │   │           │   ├── actions/
│   │   │           │   ├── cards/
│   │   │           │   ├── units/
│   │   │           │   ├── effects/
│   │   │           │   ├── events/
│   │   │           │   ├── abilities/
│   │   │           │   ├── status/
│   │   │           │   └── movement/
│   │   │           │
│   │   │           └── data/
│   │   │               ├── GameData.java
│   │   │               ├── GameDataUpdateChecker.java
│   │   │               ├── ExcelGameDataConverter.java
│   │   │               ├── GameDataValidator.java
│   │   │               ├── GameDataLoader.java
│   │   │               ├── GameDataFactory.java
│   │   │               ├── ExcelWorkbookSetup.java
│   │   │               └── schema/
│   │   │
│   │   └── resources/
│   │       ├── images/
│   │       └── game-data/
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── cardchess/
│                   ├── controller/
│                   ├── model/
│                   ├── view/
│                   └── data/
│
├── pom.xml
└── README.md
