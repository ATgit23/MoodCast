const API = 'http://localhost:8080/moodcast/api/analyze';

// ── Homepage ─────────────────────────────────────────────

function setExample(text) {
    const ta = document.getElementById('moodInput');
    if (!ta) return;
    ta.value = text;
    document.getElementById('charCount').textContent = text.length;
}

async function analyzeMood() {
    const ta     = document.getElementById('moodInput');
    const errBox = document.getElementById('errorMsg');
    const btn    = document.getElementById('analyzeBtn');

    // Properly trim all whitespace including newlines
    const text = ta.value.replace(/\s+/g, ' ').trim();

    // Validation
    if (!text || text.length === 0) {
        showError("Please type how you're feeling first."); return;
    }
    if (text.length < 3) {
        showError("Write a little more so we can understand your mood."); return;
    }

    // Loading state
    btn.disabled    = true;
    btn.textContent = 'Analyzing...';
    errBox.classList.add('hidden');

    try {
        const form = new FormData();
        form.append('text', text);

        const res  = await fetch(API, { method: 'POST', body: form });
        const data = await res.json();

        if (!res.ok) {
            showError(data.error || 'Something went wrong. Please try again.');
            return;
        }

        sessionStorage.setItem('moodResult', JSON.stringify(data));
        window.location.href = 'result.html';

    } catch (err) {
        // Backend unreachable — client-side fallback
        const fallback = clientFallback(text);
        sessionStorage.setItem('moodResult', JSON.stringify(fallback));
        window.location.href = 'result.html';

    } finally {
        btn.disabled    = false;
        btn.textContent = 'Analyze My Mood ✨';
    }
}

function showError(msg) {
    const el = document.getElementById('errorMsg');
    el.textContent = msg;
    el.classList.remove('hidden');
}

// ── Client-side fallback (when backend is unreachable) ────

function clientFallback(text) {
    const pos  = ['happy','joyful','amazing','wonderful','great','good','love',
        'excited','fantastic','blessed','grateful','cheerful','hopeful','glad'];
    const neg  = ['sad','depressed','awful','terrible','hate','angry','frustrated',
        'miserable','lonely','anxious','stressed','hopeless','tired','upset'];
    const negs = ['not','no','never',"don't","doesnt","didnt","wont","cant"];

    const words = text.toLowerCase().split(/\s+/);
    let score = 0, negate = false;

    words.forEach(w => {
        if (negs.includes(w))       { negate = true; return; }
        if (pos.includes(w))        { score += negate ? -2 :  2; negate = false; }
        else if (neg.includes(w))   { score += negate ?  2 : -2; negate = false; }
    });

    let mood;
    if      (score >=  4) mood = 'very_positive';
    else if (score >=  1) mood = 'positive';
    else if (score >= -1) mood = 'neutral';
    else if (score >= -3) mood = 'negative';
    else                  mood = 'very_negative';

    const emojiMap   = { very_positive:'🌟', positive:'😊', neutral:'😐', negative:'😔', very_negative:'💔' };
    const messageMap = {
        very_positive: "You're radiating amazing energy!",
        positive:      "Great headspace! Here's something to match your mood.",
        neutral:       "Feeling balanced? Here's something calm for you.",
        negative:      "Tough day? We've got some comfort tunes and words.",
        very_negative: "Hang in there. Here's something healing, just for you."
    };
    const quotesMap = {
        very_positive: [{ text: "Keep your face toward the sunshine.", author: "Walt Whitman" }],
        positive:      [{ text: "Believe you can and you're halfway there.", author: "T. Roosevelt" }],
        neutral:       [{ text: "The journey of a thousand miles begins with one step.", author: "Lao Tzu" }],
        negative:      [{ text: "Even the darkest night will end and the sun will rise.", author: "Victor Hugo" }],
        very_negative: [{ text: "Out of suffering have emerged the strongest souls.", author: "Kahlil Gibran" }]
    };
    const musicMap = {
        very_positive: [{ title: "Happy", artist: "Pharrell Williams", genre: "Pop" }],
        positive:      [{ title: "Good Life", artist: "OneRepublic", genre: "Pop Rock" }],
        neutral:       [{ title: "Weightless", artist: "Marconi Union", genre: "Ambient" }],
        negative:      [{ title: "Fix You", artist: "Coldplay", genre: "Alternative" }],
        very_negative: [{ title: "Everybody Hurts", artist: "R.E.M.", genre: "Alternative" }]
    };

    return {
        mood,
        emoji:   emojiMap[mood],
        message: messageMap[mood],
        quotes:  quotesMap[mood],
        music:   musicMap[mood]
    };
}

// ── Result Page ───────────────────────────────────────────

function loadResults() {
    const raw = sessionStorage.getItem('moodResult');
    if (!raw) { window.location.href = 'index.html'; return; }

    const data = JSON.parse(raw);

    // Apply mood theme to body
    document.body.classList.add('mood-' + data.mood);

    // Mood banner
    document.getElementById('moodEmoji').textContent   = data.emoji;
    document.getElementById('moodLabel').textContent   = data.mood.replace('_', ' ');
    document.getElementById('moodMessage').textContent = data.message;

    // Music cards
    const mc = document.getElementById('musicCards');
    (data.music || []).forEach(track => {
        mc.innerHTML += `
        <div class="music-card">
            <div class="mc-title">🎵 ${track.title}</div>
            <div class="mc-artist">${track.artist}</div>
            <span class="mc-genre">${track.genre}</span>
        </div>`;
    });

    // Quote cards
    const qc = document.getElementById('quoteCards');
    (data.quotes || []).forEach(q => {
        qc.innerHTML += `
        <div class="quote-card">
            <div class="qc-text">"${q.text}"</div>
            <div class="qc-author">— ${q.author}</div>
        </div>`;
    });
}