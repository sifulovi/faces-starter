/* Styles p:chart with the current theme: <p:chart extender="starterChart" .../> */
(() => {
    const charts = new Set();

    /* Canvas needs final colors, so let the browser resolve the theme variable on an element. */
    const color = variable => {
        const probe = document.createElement('span');
        probe.style.color = `var(${variable})`;
        document.body.append(probe);
        const value = getComputedStyle(probe).color;
        probe.remove();
        return value;
    };

    const style = config => {
        const number = new Intl.NumberFormat(document.documentElement.lang === 'bn' ? 'bn-BD' : 'en');
        const muted = color('--p-text-muted-color');
        const grid = color('--p-content-border-color');
        const primary = color('--p-primary-color');
        const font = { family: getComputedStyle(document.body).fontFamily, size: 13 };
        const horizontal = config.options.indexAxis === 'y';
        const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

        config.data.datasets.forEach(set => Object.assign(set, {
            backgroundColor: primary, hoverBackgroundColor: primary,
            borderRadius: 4, maxBarThickness: 22
        }));
        const category = { grid: { display: false }, border: { color: grid }, ticks: { color: muted, font } };
        const value = {
            beginAtZero: true,
            grid: { color: grid }, border: { display: false },
            ticks: { color: muted, font, precision: 0, maxTicksLimit: 5, callback: v => number.format(v) }
        };
        Object.assign(config.options, {
            responsive: true, maintainAspectRatio: false,
            animation: reduced ? false : { duration: 300 },
            interaction: { mode: 'index', axis: horizontal ? 'y' : 'x', intersect: false },
            scales: horizontal ? { x: value, y: category } : { x: category, y: value },
            plugins: {
                legend: { display: false },
                tooltip: {
                    displayColors: false, titleFont: font, bodyFont: font,
                    callbacks: { label: item => `${item.dataset.label}: ${number.format(item.raw)}` }
                }
            }
        });
    };

    window.starterChart = function () {
        style(this.cfg.config);
        charts.add(this);
    };

    /* Chart.js caches the bar colors, so draw the chart again; refresh() calls starterChart. */
    const restyle = () => requestAnimationFrame(() => [...charts].forEach(c => c.refresh(c.cfg)));
    document.addEventListener('p-theme-change', restyle);
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', restyle);
})();
