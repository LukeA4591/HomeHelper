let xValues = ["Obj1", "Obj2", "Obj3", "Obj4", "Obj5"];
let yValues = [55, 49, 44, 24, 15]
let barColors = [
    "#b91d47",
    "#00aba9",
    "#2b5797",
    "#e8c3b9",
    "#1e7145"
];

const testPieChart = document.getElementById("testPieChart")

new Chart(testPieChart, {
    type: "pie",
    data: {
        labels: xValues,
        datasets: [{
            backgroundColor: barColors,
            data: yValues
        }]
    },
    options: {
        plugins: {
            legend: {
                position: 'right'
            }
        },
        title: {
            display: true,
            text: "Test pie chart"
        }
    }
});