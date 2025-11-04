<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Menu</title>
    <style>
        <#include "css/menustyle.css">
    </style>
</head>
<body>
<div class="navbar">
    <ul>
        <li><a href="/menu">Menu</a></li>
        <li><a href="/nlpAnalyse">NLP Analyse</a></li>
    </ul>
</div>

<h1>Volltextsuche</h1>
<form action="/menu" method="post">
    <label for="speakerName">Geben Sie einen Text ein:</label>
    <input type="text" id="text" name="text" placeholder="Text" value="${text}">
    <button type="submit">Enter</button>
</form>

<#if rede?? && (rede?size > 0)>
    <div class="results">
        <#list rede as rede>
            <div class="speaker">
                <h2><a href="/speaker/${rede.rednerID}" class="button">Zum Abgeordneten</a></h2>
                <p><strong>Rede:</strong> ${rede.rede}</p>
            </div>
        </#list>
    </div>
</#if>


<h1>Abgeordnetensuche</h1>

<form action="/menu" method="post">
    <label for="speakerName">Geben Sie den Namen vom Abgeordneten ein:</label>
    <input type="text" id="speakerName" name="speakerName" placeholder="Olaf Scholz" value="${speakerName}">
    <button type="submit">Enter</button>
</form>

<#if redner?? && (redner?size > 0)>
    <div class="results">
        <#assign sortedRedner = redner?sort_by("lastname")>
        <#list sortedRedner as redner>
            <div class="speaker">
                <img src="${redner.hq_picture}" class="redner-image" alt="Bild von ${redner.surename} ${redner.lastname}" style="width: 150px; height:auto; float: right; margin-top: 15px" onerror="this.src='https://www.hsg94.com/wp-content/uploads/2019/03/kein-foto-vorhanden.png';"/>
                <h2><a href="/speaker/${redner.rednerID}" class="button">Zum Abgeordneten</a></h2>
                <p><strong>RednerID:</strong> ${redner.rednerID}</p>
                <p><strong>Vorname:</strong> ${redner.surename}</p>
                <p><strong>Nachname:</strong> ${redner.lastname}</p>
                <p><strong>Geburtstag:</strong> ${redner.birthdate}</p>
                <p><strong>Fraktion:</strong> ${redner.fraktion.name}</p>
            </div>
        </#list>
    </div>
</#if>

</body>
</html>
