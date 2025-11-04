<!DOCTYPE html>
<html lang="de">
<head>
    <script src="https://kit.fontawesome.com/7cd7b6a21d.js" crossorigin="anonymous"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Details von ${redner.surename} ${redner.lastname}</title>
    <style>
        <#include "css/style.css">
    </style>
</head>
<body>
<div class="navbar">
    <ul>
        <li><a href="/menu">Menu</a></li>
        <li><a href="/nlpAnalyse">NLP Analyse</a></li>
    </ul>
</div>
<header>
    <h1>${redner.surename} ${redner.lastname}</h1>
</header>
<div class="container">
    <div class="backcontainer">
        <a href="/menu">
            <i class="fa-solid fa-house"></i>
        </a>
    </div>


    <div class="profile-container">
        <img src="${redner.hq_picture}" class="redner-image" alt="Bild von ${redner.surename} ${redner.lastname}" onerror="this.src='https://www.hsg94.com/wp-content/uploads/2019/03/kein-foto-vorhanden.png';" />
        <div class="details">
            <p><strong>Geburtsdatum:</strong> ${redner.birthdate}</p>
            <p><strong>Geburtsort:</strong> ${redner.birthplace}</p>
            <p><strong>Geschlecht:</strong> ${redner.geschlecht}</p>
            <p><strong>Beruf:</strong> ${redner.beruf}</p>
            <p><strong>Religion:</strong> ${redner.religion}</p>
            <p><strong>Fraktion:</strong> ${redner.fraktion.name}</p>
            <p><strong>RednerID:</strong> ${redner.rednerID}</p>
        </div>
        <div class="backcontainer">
            <a href="/nlpAnalyse/redner/${redner.rednerID}">
                <i class="fa-solid fa-chart-simple"></i>
            </a>
            NLP Analyse

            <a class="pdfCon" href="/export/pdf/${redner.rednerID}" target="_blank">
                <i class="fa-solid fa-file-pdf"></i>
                Reden als PDF anzeigen
            </a>
        </div>
    </div>




    <h2>Reden:</h2>
    <#if reden?size == 0>
        <p>Keine Reden vorhanden.</p>
    <#else>
        <#assign sortedReden = reden?sort_by("datum")?reverse>
        <ul>
            <#list sortedReden as rede>
                <li>
                    <strong>RedeID: </strong>${rede.redeID} - <strong>Tagesordnungspunkt: </strong>${rede.tagesordnungspunkt} - <strong>Datum: </strong>${rede.datum} <br><br>
                    <div class="backcontainer">
                        <a href="/nlpAnalyse/${rede.redeID}">
                            <i class="fa-solid fa-chart-simple"></i>
                        </a>
                        NLP Analyse
                    </div>
                    <#list videos as videos>
                        <#if (videos.speechId?string) == (rede.redeID?string)>
                            <iframe width="640" height="360" src="${videos.VideoURL}" allowfullscreen="true"
                                    referrerpolicy="origin" style="border:none;"
                                    allow="geolocation; autoplay"
                                    sandbox="allow-same-origin allow-scripts allow-forms allow-modals allow-popups">
                            </iframe>
                        </#if>
                    </#list>

                    <#if rede.sentences?has_content>
                        <ul>
                            <#list rede.sentences as sentence>
                                <#if sentence.sentiment < 0>
                                    <li style="color: rgba(255, 0, 0, ${1 + sentence.sentiment});">
                                        ${sentence.sentence}
                                    </li>
                                <#elseif sentence.sentiment == 0>
                                    <li style="color: rgba(255, 255, 255, 1);">
                                        ${sentence.sentence}
                                    </li>
                                <#else>
                                    <li style="color: rgba(0, 255, 0, ${1 - sentence.sentiment});">
                                        ${sentence.sentence}
                                    </li>
                                </#if>
                            </#list>
                        </ul>
                    <#else>
                        <
                        <strong>Rede:</strong> ${rede.rede?replace("\\((.*?)\\)", "<i class=\"fa-solid fa-comment\"></i> <span style=\"color: yellow;\">($1)</span>", "r")} <br> <br> <br>
                    </#if>

                </li>
            </#list>
        </ul>
    </#if>

    <#--
<#if comments?has_content>
    <h3>Kommentare:</h3>
    <ul>
        <#list comments as comment>
            <li>
                <strong>ID: </strong>${comment.id}<br><br>
                <strong>Kommentar: </strong>${comment.text}<br><br>
                <strong>SpeakerID: </strong>${comment.speakerID}<br><br>
                <strong>RedeID: </strong>${comment.speechID}<br><br>
            </li>
        </#list>
    </ul>
<#else>
    <p>Keine Kommentare vorhanden.</p>
</#if>
-->



</div>
</body>
</html>