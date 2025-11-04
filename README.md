# Multimodal_Parliament_Explorer_6_3

## Name
multimodal_parliament_explorer_6_3

## Description
Dieser Multimodal Parliament Explorer ist eine Applikation die Reden von Abgeoordneten aus der 20. Legislatur, anaylisert, verarbeitet und visualsiert.
Diese analysierten Reden werden auf einer Local Website dargestellt, wo der Nutzer dann mit den Reden interagieren kann. Es ist möglich die 
analysierten Reden, nach bestimmten kriterien wie Zum Beispiel, Datum, Partei oder als alleiniger Filter, nach Topics zu filtern.
Die analysierten Reden werden mit NLP analysiert und die einzelnen Resultate mit Diagrammen auf der Website visuell dargestellt.
Dem Nutzer ist es ebenfalls möglich einzelne Reden als PDF ausgeben zu lassen.


## Installation and Requirements
Bevor das Programm gestartet werden kann müssen paar Schritte erfüllt werden:
- Für die NLP Analyse muss bei der Run/Debug Configuration eine Application gesetzt werden:
  - Befindet man sich auf IntelliJ dann muss man auf der Menüleiste zu "Run"
  - Dann auf "Edit Configuration"
  - Hier auf das "+" also "add new Configuration"
  - Hier auf modifiy options und dann "add VM options"
  - Als VM options gibt man folgendes ein: --add-opens java.base/java.util=ALL-UNNAMED und -Didea.dynamic.classpath=true
  - und wählt "main" als main Klasse
- Für den PDF export muss in den Linux Terminal folgendes installiert werden:
  - sudo apt install texlive-latex-base
- Für die Nutzung des Programms ist die Installation von Google Chrome erforderlich  


## Authors
Ziad El Jomaa,
Muhammed Memet Agir und
Yassine Chamlal


## Project status

