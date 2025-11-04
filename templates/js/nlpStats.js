/**
 * In dieser .js Klasse enstehen die nötigen Diagramme
 */

// Diagramme erstellen
document.addEventListener("DOMContentLoaded", () => {
    console.log("Seite geladen. Erstelle Diagramme...");


    // Daten holen
    const posData = window.posData;
    const sentimentData = window.sentimentData
    const topicsData = window.topics
    console.log("POS-Daten:", posData);

    createBarChart(posData);
    createRadarChart(sentimentData)
    createBubbleChart(topicsData);

});

/**
 * Diese Funktion erstellt das Balken diegramm indem es Die Pos typen auf der x-achse und die Anzahl der POS-Typen in der
 * y-achse notiert.
 * @param data
 */

// Funktion für BarChart
function createBarChart(data) {
    const width = 900;
    const height = 685;
    const marginTop = 20;
    const marginRight = 20;
    const marginLeft = 100;
    const marginBottom = 40;

    //Nach Anzahl Sortieren
    data.sort((a, b) => d3.descending(a.count, b.count))


    const svg = d3.select("#barChart")
        .append("svg")
        .attr("width", width + marginLeft + marginRight)
        .attr("height", height + marginTop + marginBottom)
        .append("g")
        .attr("transform", `translate(${r"${marginLeft}"},${r"${marginTop}"})`);



    // X und Y Skala
    const x = d3.scaleBand()
            .domain(data.map(d => d.pos))
            .range([0, width])
            .padding(0.2);


    const y = d3.scaleLinear()
        .domain([0, d3.max(data, d => d.count) + 10])
        .range([height, 0]);


    // X-Achse
    svg.append("g")
        .attr("transform", `translate(0, ${r"${height}"})`)
        .call(d3.axisBottom(x))
        .selectAll("text")
        .style("font-size", "12px");

    // Y-Achse
    svg.append("g")
        .call(d3.axisLeft(y))
        .selectAll("text")
        .style("font-size", "12px");


    // Balken hinzufügen
    svg.append("g")
        .attr("fill", "blue")
        .selectAll("rect")
        .data(data)
        .join("rect")
        .attr("x", d => x(d.pos))
        .attr("y",  d => y(d.count))
        .attr("width", x.bandwidth())
        .attr("height", d => height - y(d.count));

    // Beschriftung der Balken
    svg.selectAll(".label")
        .data(data)
        .enter()
        .append("text")
        .attr("class", "label")
        .attr("x", d => x(d.pos) + x.bandwidth() / 2)
        .attr("y", d => y(d.count) - 5)
        .attr("text-anchor", "middle")
        .attr("fill", "blue")
        .style("font-size", "12px")
        .text(d => d.count);
}


/**
 * Diese Methode erzeugt das Radar DIagramm, indem es eine Anzahl bekommt wie Häufig die bestimmten Kriterien aus dem Backend eintreffen.
 * @param data
 */
function createRadarChart(data) {
    const width = 500;
    const height = 500;
    const radius = Math.min(width, height) / 2 - 60;

    // Kategorien und Werte trennen
    const categories = Object.keys(data);
    const values = Object.values(data);

    // Anzahl der Achsen
    const numOfAxes = categories.length;

    // Skala und skalierung
    const circleSlice = (Math.PI * 2) / numOfAxes;
    const maxValue = Math.max(...values) || 1;
    const rScale = d3.scaleLinear().domain([0, maxValue + 1]).range([0, radius]);


    const svg = d3.select("#radarChart")
        .append("svg")
        .attr("width", width)
        .attr("height", height)
        .append("g")
        .attr("transform", `translate( ${r"${width / 2}"} , ${r"${height / 2}"} )`);

    // Achsenlinien
    const circleWeb = svg.append("g").attr("class", "circleWeb");

    circleWeb.selectAll(".levels")
        .data(d3.range(1, 6))
        .enter()
        .append("circle")
        .attr("r", d => (d / 5) * radius)
        .attr("stroke", "gray")
        .attr("fill", "none")


    // Achsen und Labels
    categories.forEach((category, i) => {
        const angle = circleSlice * i - Math.PI / 2;
        const x = Math.cos(angle) * radius;
        const y = Math.sin(angle) * radius;


        // Achsenlinie
        svg.append("line")
            .attr("x1", 0)
            .attr("y1", 0)
            .attr("x2", x)
            .attr("y2", y)
            .attr("stroke", "black");

        // Labels
        svg.append("text")
            .attr("x", x * 1.2)
            .attr("y", y * 1.1)
            .attr("text-anchor", "middle")
            .attr("alignment-baseline", "middle")
            .style("font-size", "12px")
            .text(category);
    });

    // Datenpunkte als Polar Koordinaten
    const radarData = categories.map((category, i) => {
        const angle = circleSlice * i - Math.PI / 2;
        return {
            x: Math.cos(angle) * rScale(data[category]),
            y: Math.sin(angle) * rScale(data[category])
        };
    });

    // Radar Fläche zeichnen
    const radarLine = d3.line()
        .x(d => d.x)
        .y(d => d.y)

    svg.append("path")
        .datum(radarData)
        .attr("d", radarLine)
        .attr("stroke", "blue")
        .attr("fill", "blue")
        .attr("opacity", 0.6);

    // Datenpunkte als Kreise zeigen
    svg.selectAll(".radarCircle")
        .data(radarData)
        .enter()
        .append("circle")
        .attr("cx", d => d.x)
        .attr("cy", d => d.y)
        .attr("r", 3)
        .attr("fill", "blue")
        .attr("stroke", "black");
}

// Funktion zum Erstellen des Bubble Charts
function createBubbleChart(data) {
    const width = 800;
    const height = 800;

    // Farbskala für die Themen
    const color = d3.scaleOrdinal(d3.schemeCategory10);

    // Erstellen des SVG-Elements
    const svg = d3.select("#topicChart").append("svg")
        .attr("width", width)
        .attr("height", height)
        .attr("class", "chart");

    // Pack layout zur Gruppierung der Blasen
    const pack = d3.pack()
        .size([width, height])
        .padding(1.5);

    const root = d3.hierarchy({children: data})
        .sum(d => d.score); // Definiert den Wert, nach dem die Blasengröße bestimmt wird

    // Erstellen der Blasen
    const node = svg.selectAll(".node")
        .data(pack(root).leaves())
        .enter().append("g")
        .attr("class", "node")
        .attr("transform", d => `translate(${r"${d.x}"},${r"${d.y}"})`);


    // Hinzufügen der Kreise
    node.append("circle")
        .attr("r", d => d.r)
        .style("fill", d => color(d.data.topic));

    // Hinzufügen der Textlabels
    node.append("text")
        .attr("dy", ".2em")
        .style("text-anchor", "middle")
        .text(d => d.data.topic) // Kürzt den Text, wenn er zu lang ist
        .attr("font-size", d => d.r / 5)
        .attr("fill", "white");

    // Optional: Hinzufügen der Score-Werte
    node.append("text")
        .attr("dy", "1.3em")
        .style("text-anchor", "middle")
        .text(d => d.data.score.toFixed(0))
        .attr("font-size", d => d.r / 5)
        .attr("fill", "white");
}






