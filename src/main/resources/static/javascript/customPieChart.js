let xValues = [
    "Miscellaneous",
    "Material",
    "Labour",
    "Equipment",
    "Professional Services",
    "Permit",
    "Cleanup",
    "Delivery"
];

let yValues = [
    miscExpenses,
    materialExpenses,
    labourExpenses,
    equipmentExpenses,
    serviceExpenses,
    permitExpenses,
    cleanupExpenses,
    deliveryExpenses
];

let barColors = [
    "#7F7F7F",  // Miscellaneous
    "#E06B29",  // Material
    "#BF4353",  // Labour
    "#B28C7F",  // Equipment
    "#7857E6",  // Professional Services
    "#D4B400",  // Permit
    "#4A9B58",  // Cleanup
    "#5F9DE1"   // Delivery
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