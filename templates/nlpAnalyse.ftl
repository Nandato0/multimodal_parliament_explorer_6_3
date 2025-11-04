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
<div class="container">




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


        
        <div style="display: flex; flex-wrap: wrap; gap: 10px;">
            <h3>Legende</h3>
            <div style="display: flex; flex-direction: column; gap: 5px;">
                <strong>Named Entities:</strong>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #FFD700; border: 1px solid #000;"></span> LOC (Location)</div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #ADFF2F; border: 1px solid #000;"></span> PER (Person)</div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #60b8a9; border: 1px solid #000;"></span> ORG (Organization)</div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #45c2ec; border: 1px solid #000;"></span> MISC (Miscellaneous)</div>
            </div>

            <strong>POS-Tags:</strong>
            <div style="display: flex; flex-direction: column; gap: 5px;">
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #e53535; border: 1px solid #000;"></span> ADV </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #609cec; border: 1px solid #000;"></span> ADJ </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #0115ec; border: 1px solid #000;"></span> NOUN </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #dd06ec; border: 1px solid #000;"></span> PUNCT </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #FF6347; border: 1px solid #000;"></span> CCONJ </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #8A2BE2; border: 1px solid #000;"></span> ADP </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #00CED1; border: 1px solid #000;"></span> DET </div>
            </div>
            <div style="display: flex; flex-direction: column; gap: 5px;">
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #FF69B4; border: 1px solid #000;"></span> VERB </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #00FA9A; border: 1px solid #000;"></span> PROPN </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #CD5C5C; border: 1px solid #000;"></span> PRON </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #FFA500; border: 1px solid #000;"></span> SCONJ </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #DA70D6; border: 1px solid #000;"></span> PART </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #B0C4DE; border: 1px solid #000;"></span> NUM </div>
                <div><span style="display: inline-block; width: 16px; height: 16px; background-color: #D3D3D3; border: 1px solid #000;"></span> X (Other)</div>
            </div>
        </div>

    </div>





    <h3>
        <h1>POS-Daten für Rede ${redeID?if_exists}</h1>
        <p>RednerID: ${rednerID?if_exists}</p>
    </h3>

    <button onclick="toggleColors()">POS</button>
    <button onclick="toggleColorsPOS()">NamedEntity</button>

    <p id="text">
        ${fullText}
    </p>
    <div id="chartContainer">
        <div id="sunburstChart" class="chart"></div>
        <div id="barChart" class="chart"></div>
        <div id="radarChart" class="chart"></div>
        <div id="topicChart" class="chart"></div>
    </div>

</div>


<script>
    window.posData = ${posDataJson};
    window.namedEntityData = ${namedEntity};
    window.sentimentData = ${sentimentJson};
    window.topics = ${topics};
</script>

<script>
    var colorsVisible = true;
    function toggleColors() {
        var elems = document.getElementsByClassName("primary");
        for (var i = 0; i < elems.length; i++) {
            if (colorsVisible) {
                elems[i].style.backgroundColor = "transparent";
            } else {
                var color = elems[i].getAttribute("data-color");
                elems[i].style.backgroundColor = color;
            }
        }
        colorsVisible = !colorsVisible;
    }
</script>


<script>
    var colorsVisible = true;
    function toggleColorsPOS() {
        var elems = document.getElementsByClassName("secondary");
        for (var i = 0; i < elems.length; i++) {
            if (colorsVisible) {
                elems[i].style.backgroundColor = "transparent";
            } else {
                var color = elems[i].getAttribute("data-color");
                elems[i].style.backgroundColor = color;
            }
        }
        colorsVisible = !colorsVisible;
    }
</script>




</body>
</html>
