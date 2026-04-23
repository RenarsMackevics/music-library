const albumApi = "/albums";
const trackApi = "/tracks";

let selectedAlbum = null;

async function loadAlbums() {
    const response = await fetch(albumApi);
    const albums = await response.json();

    const albumList = document.getElementById("albumList");
    albumList.innerHTML = "";

    if (!albums.length) {
        albumList.innerHTML = `<div class="empty-state">No albums yet.</div>`;
        return;
    }

    albums.forEach(album => {
        const card = document.createElement("div");
        card.className = "album-card";

        const safeImage = album.imageUrl && album.imageUrl.trim() !== ""
            ? album.imageUrl
            : "https://via.placeholder.com/300x300?text=No+Image";

        card.innerHTML = `
            <img class="album-cover" src="${safeImage}" alt="${escapeHtml(album.title)}">
            <div class="album-info">
                <h3>${escapeHtml(album.title)}</h3>
                <p><strong>Artist:</strong> ${escapeHtml(album.artist)}</p>
                <p><strong>Year:</strong> ${album.year}</p>
                <p><strong>ID:</strong> ${album.id}</p>
            </div>
            <div class="album-actions">
                <button class="primary-btn" onclick="openAlbum(${album.id}, '${escapeJs(album.title)}', '${escapeJs(album.artist)}', ${album.year}, '${escapeJs(album.imageUrl || "")}')">Open</button>
                <button class="danger-btn" onclick="deleteAlbum(${album.id})">Delete</button>
            </div>
        `;

        albumList.appendChild(card);
    });
}

async function addAlbum() {
    const title = document.getElementById("albumTitle").value.trim();
    const artist = document.getElementById("albumArtist").value.trim();
    const year = document.getElementById("albumYear").value.trim();
    const imageUrl = document.getElementById("albumImageUrl").value.trim();

    if (!title || !artist || !year) {
        alert("Please fill in title, artist, and year.");
        return;
    }

    await fetch(albumApi, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            title: title,
            artist: artist,
            year: parseInt(year),
            imageUrl: imageUrl
        })
    });

    document.getElementById("albumTitle").value = "";
    document.getElementById("albumArtist").value = "";
    document.getElementById("albumYear").value = "";
    document.getElementById("albumImageUrl").value = "";

    loadAlbums();
}

async function deleteAlbum(id) {
    if (!confirm("Delete this album?")) {
        return;
    }

    await fetch(`${albumApi}/${id}`, {
        method: "DELETE"
    });

    if (selectedAlbum && selectedAlbum.id === id) {
        goBack();
    }

    loadAlbums();
}

function openAlbum(id, title, artist, year, imageUrl) {
    selectedAlbum = { id, title, artist, year, imageUrl };

    document.getElementById("mainView").classList.add("hidden");
    document.getElementById("albumView").classList.remove("hidden");

    const safeImage = imageUrl && imageUrl.trim() !== ""
        ? imageUrl
        : "https://via.placeholder.com/500x500?text=No+Image";

    document.getElementById("selectedAlbumInfo").innerHTML = `
        <div class="selected-album-layout">
            <img class="selected-album-cover" src="${safeImage}" alt="${escapeHtml(title)}">
            <div class="selected-album-text">
                <h2>${escapeHtml(title)}</h2>
                <p><strong>Artist:</strong> ${escapeHtml(artist)}</p>
                <p><strong>Year:</strong> ${year}</p>
                <p><strong>Album ID:</strong> ${id}</p>
            </div>
        </div>
    `;

    loadTracks();
}

function goBack() {
    selectedAlbum = null;
    document.getElementById("albumView").classList.add("hidden");
    document.getElementById("mainView").classList.remove("hidden");
}

async function loadTracks() {
    if (!selectedAlbum) return;

    const response = await fetch(trackApi);
    const tracks = await response.json();

    const trackList = document.getElementById("trackList");
    trackList.innerHTML = "";

    const filteredTracks = tracks.filter(track => track.album && track.album.id === selectedAlbum.id);

    if (!filteredTracks.length) {
        trackList.innerHTML = `<div class="empty-state">No tracks yet.</div>`;
        return;
    }

    filteredTracks.forEach(track => {
        const card = document.createElement("div");
        card.className = "track-card";

        card.innerHTML = `
            <div class="track-info">
                <h3>${escapeHtml(track.title)}</h3>
                <p><strong>Duration:</strong> ${track.duration} sec</p>
                <p><strong>ID:</strong> ${track.id}</p>
            </div>
            <div class="track-actions">
                <button class="danger-btn" onclick="deleteTrack(${track.id})">Delete</button>
            </div>
        `;

        trackList.appendChild(card);
    });
}

async function addTrack() {
    if (!selectedAlbum) return;

    const title = document.getElementById("trackTitle").value.trim();
    const duration = document.getElementById("trackDuration").value.trim();

    if (!title || !duration) {
        alert("Please fill in track title and duration.");
        return;
    }

    await fetch(trackApi, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            title: title,
            duration: parseInt(duration),
            album: {
                id: selectedAlbum.id
            }
        })
    });

    document.getElementById("trackTitle").value = "";
    document.getElementById("trackDuration").value = "";

    loadTracks();
}

async function deleteTrack(id) {
    if (!confirm("Delete this track?")) {
        return;
    }

    await fetch(`${trackApi}/${id}`, {
        method: "DELETE"
    });

    loadTracks();
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function escapeJs(value) {
    return String(value ?? "")
        .replaceAll("\\", "\\\\")
        .replaceAll("'", "\\'");
}

loadAlbums();