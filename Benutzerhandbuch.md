# Multimodal_Parliament_Explorer_6_3

## Name
multimodal_parliament_explorer_6_3

## Description
Dieser Multimodal Parliament Explorer ist eine Applikation die Reden von Abgeoordneten aus der 20. Legislatur, anaylisert, verarbeitet und visualsiert.
Diese analysierten Reden werden auf einer Local Website dargestellt, wo der Nutzer dann mit den Reden interagieren kann. Es ist möglich die
analysierten Reden, nach bestimmten kriterien wie Zum Beispiel, Datum, Partei oder als alleiniger Filter, nach Topics zu filtern.
Die analysierten Reden werden mit NLP analysiert und die einzelnen Resultate mit Diagrammen auf der Website visuell dargestellt.
Dem Nutzer ist es ebenfalls möglich einzelne Reden als PDF ausgeben zu lassen.

## Wie man es benutzt

### Installation and Requirements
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
- Für die Nutzung des Programms ist die installation von Google Chrome erforderlich

### Menu 
Starten Sie die Main Klassen, nach ca. 2 minuten sollte das Laden beendet sein. Nun öffne die Seite http://localhost:7777/ oder http://localhost:7777/menu.
Nun befinden sich sich auf der Menu Seite. Hier Können Sie sich die Informationen der einzelnen Abgeordneten ansehen
![](/benutzerhandbuch/Menu.png)
#### Navigation 
Auf jeder Seite befindet sich eine Nav bar mithilfe der sie Sie immer zurück zum Menu oder zur NLP anlyse gehen können.
Zudem haben Sie die Möglichkeit zu der Seite eines Abgeordneten zu gehen.
![](benutzerhandbuch/MenuNav.png)

#### Funktion
Volltextsuche: Geben Sie ein wort (Satz) ein nach dem Sie suchen möchten und klicken sie auf enter. Alle Reden mit dem einegegeben wort (Satz) werden angezeigt.
Abgeordneten Suche: Geben Sie einen namen oder Teil eines Namens ein und es werden alle Abgeordneten angeziegt mit diesen Namen:
![](/benutzerhandbuch/MenuFunk.png)
Beispiel der Volltextsuche
![](/benutzerhandbuch/MenuVolltextSucheBei.png)
Beispiel der Abgeordnetensuche
![](/benutzerhandbuch/MenuAbBei.png)
### Abgeordnetenseite
Klicken sie auf ein beliebegen Abgeordneten und Sie kommen auf seine Seite: Hier können Sie sich jede Rede des Abgeordneten in der 20 Wahlperiode ansehen
#### Navigation
Sie könne zurück zum Menu zurück oder zur NlP Analyse.
Dann geht es über den oberene rechten NLP analyse Knopf zu der NLP analyse aller reden des Abgeordneten oder über den einzelnen Knöpfen neben den Reden zu der NLP Analyse der einzelnen Rede.
Zduem geht es über den oberen Rechten Knopf zu den Reden export als PDF.
![](/benutzerhandbuch/AbgNav.png)
#### Extras
Zu den ausgewählten Topic existiern dann noch die eingebunden Videos.
Hier am Beispiel Jürgen Hardt. abrufbar über http://localhost:7777/speaker/11004050
![](/benutzerhandbuch/Abgextra.png)
### NLP Abgeordneter

#### NLP alle Reden eines Abgeorneten
Klicken sie auf den Knopf: hier Sehen Sie dann die 4 Visualisierungen aller Reden des Abgeordneten
##### Navigation 
Auf dem haus Icon kommen sie zur Abgeordneten Seite zurück oder über die Navbar zum Menu oder zur NLP analyse.
![](/benutzerhandbuch/AbgNLpAlle.png)
#### NLP einzlene Rede
Hier können sie die markierte Rede sich angucken oder die Visualiesierungen (Charts)
##### toogeln
Im Standard sind POS und NamedEntities aktiviert. Klicken Sie auf den Knopf um die jeweiligen Markierungen auszublenden.
![](/benutzerhandbuch/AbgNLpRedePosNe.png)
Ohne POS:
![](/benutzerhandbuch/AbgNLpRedeNE.png)
##### Sentiment
hovern Sie über den Icon um das Sentiment nach jedem Satz zu sehen
![](/benutzerhandbuch/AbgNLpRedeSentiment.png)
### Redenexporter
Klicken SIe auf den Knopf auf der Abgeordnetenseite um die Pdf zu öffnen.
#### Disclaimer falls die Contents nicht erscheinen sollten, einmal refreshen.
![](/benutzerhandbuch/RedenExport.png)
![](/benutzerhandbuch/RedenExportContents.png)
### NLP Analyse
#### Die NLP Analyse ist auf 500 Dokumente begrenzt aufgrund von Perfomance (Alle Reden sind Möglich)
Auf der NLP Analyse haben Sie verschiedene Möglichkeiten die Visualiesierungen:
Filtern Sie nach Reden zwischen zwei Daten, nach Reden einer Bestimmten Partei, beides in Kombination oder nach einen bestimmten Thema.
Thema suche ist auch in Kombination mit Parteien möglich jedoch nicht in Kombination mit Datum.  
![](/benutzerhandbuch/NlpAnalysefilter.png)

## Authors
Ziad El Jomaa,
Muhammed Memet Agir und
Yassine Chamlal


## Extra Information
Bitte parsen Sie keine Sokumente in die Datenbank.

Alle XMI Reden wurden aufgrund der Menge nicht ins Gitlab gepusht.
Falls gewollt ist die XMI Parser klasse zu testen, dann kann man das machen indem man eine neue collection erstellt und in der XMIParser Klasse in Zeile 117. Den namen der Collection ändert.
Dies parst dann 6 Protokolle in die Datenbank. Falls man das über alle XMi Protokolle machen soll ist dies auch möglich (ändern Sie dazu den Folderpath in Zeile 58) wird auf PCs mit 16Gb Ram ca. 1:30 Stunden.
