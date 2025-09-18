async function getMentions() {
    const res = await fetch(baseUrl + '/getMentions');
    return res.json(); // parse JSON body
}

document.addEventListener('DOMContentLoaded', async () => {
    try {
        let mentions = await getMentions();
        console.log(mentions);
    } catch (err) {
        console.error('Error fetching mentions:', err);
    }
});
