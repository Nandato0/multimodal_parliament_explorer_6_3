<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <title>NLP Analyse</title>
    <style>
        <#include "css/nlpAnalyseStyle.css">
    </style>
    <script src="https://d3js.org/d3.v7.min.js"></script>
    <script src="https://code.jquery.com/jquery-3.7.1.min.js" integrity="sha256-/JqT3SQfawRcv/BIHPThkBvs0OEvtFFmqPF/lYI/Cxo=" crossorigin="anonymous"></script>
    <script src="https://kit.fontawesome.com/7cd7b6a21d.js" crossorigin="anonymous"></script>
    <script type = "module"><#include "js/sunburst.js"></script>
    <script type = "module"><#include "js/nlpStats.js"></script>
    <style>

    </style>
</head>
<body>
<div class="navbar">
    <ul>
        <li><a href="/menu">Menu</a></li>
        <li><a href="/nlpAnalyse">NLP Analyse</a></li>
    </ul>
</div>

<form action="/nlpAnalyse" method="post">
    <label for="startDate">Startdatum </label>
    <input type="date" id="startDate" name="startDate" placeholder="26.10.2021">

    <label for="endDate">Enddatum :</label>
    <input type="date" id="endDate" name="endDate" placeholder="25.03.2025">

    <label for="party">Partei:</label>
    <select name="party" id="party">
        <option value="">Nach welcher partei möchtest du Filtern</option>
        <option value="CDU">CDU</option>
        <option value="CSU">CSU</option>
        <option value="SPD">SPD</option>
        <option value="FDP">FDP</option>
        <option value="BÜNDNIS 90/DIE GRÜNEN">Die Grünen</option>
        <option value="DIE LINKE.">Die Linke</option>
        <option value="AfD">AFD</option>
        <option value="BSW">BSW</option>
        <option value="Plos">Parteilos</option>
    </select>

    <label for="topic">Topics:</label>
    <select name="topics" id="topics">
        <option value="">Nach welchen Topics willst du filtern (nur alleine Möglich oder mit Partei möglich)</option>
        <option value="Goverment">Goverment</option>
        <option value="Civil">Civil</option>
        <option value="International">International</option>
        <option value="Macroeconomics">Macroeconomics</option>
        <option value="Environment">Enviroment</option>
        <option value="Immigration">Immigration</option>
        <option value="Labor">Labor</option>
        <option value="Defense">Defense</option>
        <option value="Transportation">Transportation</option>
        <option value="Education">Education</option>
        <option value="Housing">Housing</option>
        <option value="Energy">Energy</option>
        <option value="Foreign">Foreign</option>
        <option value="Health">Health</option>
        <option value="Public">Public</option>
        <option value="Technology">Technology</option>
        <option value="Domestic">Domestic</option>
        <option value="Agriculture">Agriculture</option>
        <option value="Culture">Culture</option>
    </select>

    <button type="submit">Filtern</button>
</form>


<div id="chartContainer">
    <div id="sunburstChart" class="chart"></div>
    <div id="barChart" class="chart"></div>
    <div id="radarChart" class="chart"></div>
    <div id="topicChart" class="chart"></div>
</div>

<script>
    window.posData = ${posDataJson};
    window.namedEntityData = ${namedEntity};
    window.sentimentData = ${sentimentJson};
    window.topics = ${topics};
</script>

</body>
</html>
