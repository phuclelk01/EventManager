
// Firebase Database URL

const DATABASE_URL =
    "https://eventmanager2-e8853-default-rtdb.asia-southeast1.firebasedatabase.app";

const FAVOURITE_KEY = "favouriteEvents";

// Application data

let events = [];

let sessions = [];

let favourites = [];

let isLoading = false;

let hasLoadedData = false;

let selectedEventId = null;

let currentPage = "home";

let previousPage = "home";

let toastTimer;


// Convert Firebase data to array

function toArray(data) {

    if (!data) {

        return [];

    }

    return Object.values(data).filter(item =>

        item !== null &&
        typeof item === "object"

    );

}


// Protect HTML content

function escapeHTML(value) {

    return String(value ?? "")

        .replace(/&/g, "&amp;")

        .replace(/</g, "&lt;")

        .replace(/>/g, "&gt;")

        .replace(/"/g, "&quot;")

        .replace(/'/g, "&#39;");

}


// Display status

function showStatus(message, error = false) {

    const status =
        document.getElementById("statusMessage");

    status.textContent = message;

    status.classList.toggle("error", error);

}


// Display notification

function showToast(message) {

    const toast =
        document.getElementById("toastMessage");

    clearTimeout(toastTimer);

    toast.textContent = message;

    toast.classList.remove("hidden");

    toastTimer = setTimeout(() => {

        toast.classList.add("hidden");

    }, 2000);

}


// Load favourites from LocalStorage

function loadFavourites() {

    try {

        const saved =
            localStorage.getItem(FAVOURITE_KEY);

        const data = JSON.parse(saved || "[]");

        favourites = Array.isArray(data)

            ? [...new Set(data.map(String))]

            : [];

    } catch (error) {

        favourites = [];

        console.error(error);

    }

}


// Save favourites

function saveFavourites() {

    try {

        localStorage.setItem(

            FAVOURITE_KEY,

            JSON.stringify(favourites)

        );

        return true;

    } catch (error) {

        console.error(error);

        showToast("Unable to save favourites");

        return false;

    }

}


// Check favourite status

function isFavourite(eventId) {

    return favourites.includes(

        String(eventId)

    );

}


// Add or remove favourite

function toggleFavourite(eventId) {

    const id = String(eventId);

    const oldFavourites = [...favourites];

    let message;

    if (isFavourite(id)) {

        favourites = favourites.filter(

            item => item !== id

        );

        message = "Removed from Favourites";

    } else {

        favourites.push(id);

        message = "Added to Favourites";

    }

    if (!saveFavourites()) {

        favourites = oldFavourites;

        return;

    }

    updateStatistics();

    if (currentPage === "home") {

        searchEvents();

    }

    if (currentPage === "favourites") {

        renderFavourites();

    }

    if (currentPage === "detail") {

        updateDetailFavouriteButton();

    }

    showToast(message);

}


// Remove deleted events from favourites

function cleanFavourites() {

    if (!hasLoadedData) {

        return;

    }

    const validIds = new Set(

        events.map(event =>

            String(event.eventId)

        )

    );

    const oldFavourites = [...favourites];

    favourites = favourites.filter(id =>

        validIds.has(id)

    );

    if (!saveFavourites()) {

        favourites = oldFavourites;

    }

}


// Fetch Firebase data

async function fetchData(path) {

    const response = await fetch(

        DATABASE_URL + "/" + path + ".json",

        {

            cache: "no-store"

        }

    );

    if (!response.ok) {

        throw new Error(

            "Firebase error: " + response.status

        );

    }

    return await response.json();

}


// Load all data

async function loadData() {

    if (isLoading) {

        return;

    }

    isLoading = true;

    showHome();

    showStatus("Loading events...");

    try {

        const results = await Promise.all([

            fetchData("events"),

            fetchData("sessions")

        ]);

        events = toArray(results[0]);

        sessions = toArray(results[1]);

        hasLoadedData = true;

        cleanFavourites();

        updateStatistics();

        searchEvents();

        if (currentPage === "favourites") {

            renderFavourites();

        }

        if (currentPage === "detail") {

            const eventExists = events.some(event =>

                String(event.eventId) ===
                String(selectedEventId)

            );

            if (eventExists) {

                showEventDetails(selectedEventId);

            } else {

                showHome();

                showToast("Event no longer available");

            }

        }

    } catch (error) {

        showStatus(

            "Unable to load data. "
            + "Check your Internet connection. "
            + error.message,

            true

        );

        showToast("Unable to refresh events");

        console.error(error);

    } finally {

        isLoading = false;

    }

}


// Update statistics

function updateStatistics() {

    document.getElementById(

        "totalEvents"

    ).textContent = events.length;

    document.getElementById(

        "totalSessions"

    ).textContent = sessions.length;

    document.getElementById(

        "totalFavourites"

    ).textContent = favourites.length;

}


// Get sessions of selected event

function getEventSessions(eventId) {

    return sessions.filter(session =>

        String(session.eventId) ===
        String(eventId)

    );

}


// Create reusable Event Card

function createEventCard(event, favouritePage = false) {

    const card = document.createElement("article");

    card.className = "event-card";

    const selected = isFavourite(event.eventId);

    const sessionCount =
        getEventSessions(event.eventId).length;

    card.innerHTML = `

        <div class="event-card-header">

            <h3>
                ${escapeHTML(event.eventName)}
            </h3>

            <button
                class="heart-button
                ${selected ? "selected" : ""}"
                aria-label="${selected
                    ? "Remove from favourites"
                    : "Add to favourites"}">

                ${selected ? "♥" : "♡"}

            </button>

        </div>

        <p>

            Date:
            ${escapeHTML(event.eventDate)}

        </p>

        <p>

            Organiser:
            ${escapeHTML(event.organiser)}

        </p>

        <p>

            Location:
            ${escapeHTML(event.location)}

        </p>

        <span class="session-count">

            ${sessionCount} Sessions

        </span>

    `;

    // Heart button

    const heartButton =
        card.querySelector(".heart-button");

    heartButton.addEventListener("click", () => {

        toggleFavourite(event.eventId);

    });

    // View details button

    const detailButton =
        document.createElement("button");

    detailButton.className = "primary-button";

    detailButton.textContent = "View Details";

    detailButton.addEventListener("click", () => {

        showEventDetails(event.eventId);

    });

    card.appendChild(detailButton);

    // Remove button for favourite page

    if (favouritePage) {

        const removeButton =
            document.createElement("button");

        removeButton.className = "remove-button";

        removeButton.textContent =
            "Remove from Favourites";

        removeButton.addEventListener("click", () => {

            toggleFavourite(event.eventId);

        });

        card.appendChild(removeButton);

    }

    return card;

}


// Display event list

function renderEvents(eventArray) {

    const eventList =
        document.getElementById("eventList");

    eventList.innerHTML = "";

    if (eventArray.length === 0) {

        eventList.innerHTML = `

            <div class="empty-message">

                No events found.

            </div>

        `;

        return;

    }

    eventArray.forEach(event => {

        eventList.appendChild(

            createEventCard(event)

        );

    });

}


// Format search date

function formatSearchDate(value) {

    if (!value) {

        return "";

    }

    const parts = value.split("-");

    return parts[2] + "/"
        + parts[1] + "/"
        + parts[0];

}


// Search by name and date

function searchEvents() {

    const keyword = document.getElementById(

        "searchName"

    ).value.trim().toLowerCase();

    const dateInput = document.getElementById(

        "searchDate"

    ).value;

    const selectedDate =
        formatSearchDate(dateInput);

    const filteredEvents = events.filter(event => {

        const eventName = String(

            event.eventName ?? ""

        ).toLowerCase();

        const matchesName =

            keyword === "" ||
            eventName.includes(keyword);

        const matchesDate =

            selectedDate === "" ||
            event.eventDate === selectedDate;

        return matchesName && matchesDate;

    });

    renderEvents(filteredEvents);

    if (hasLoadedData) {

        showStatus(

            filteredEvents.length + " event(s) found"

        );

    }

}


// Reset search

function resetSearch() {

    document.getElementById(

        "searchName"

    ).value = "";

    document.getElementById(

        "searchDate"

    ).value = "";

    searchEvents();

}


// Change visible page

function changePage(page) {

    currentPage = page;

    document.getElementById("homePage")

        .classList.toggle(

            "hidden", page !== "home"

        );

    document.getElementById("detailPage")

        .classList.toggle(

            "hidden", page !== "detail"

        );

    document.getElementById("favouritePage")

        .classList.toggle(

            "hidden", page !== "favourites"

        );

    document.getElementById("navHome")

        .classList.toggle(

            "active", page === "home"

        );

    document.getElementById("navFavourite")

        .classList.toggle(

            "active", page === "favourites"

        );

    window.scrollTo(0, 0);

}


// Show Home Page

function showHome() {

    selectedEventId = null;

    changePage("home");

    if (hasLoadedData) {

        searchEvents();

    }

}


// Show Favourite Page

function showFavourites() {

    selectedEventId = null;

    changePage("favourites");

    renderFavourites();

}


// Display favourite events

function renderFavourites() {

    const favouriteList =
        document.getElementById("favouriteList");

    const favouriteCount =
        document.getElementById("favouriteCount");

    favouriteList.innerHTML = "";

    favouriteCount.textContent =
        favourites.length;

    if (!hasLoadedData) {

        favouriteList.innerHTML = `

            <div class="empty-message">

                Connect to the Internet and refresh
                to view your saved events.

            </div>

        `;

        return;

    }

    const favouriteEvents = events.filter(event =>

        isFavourite(event.eventId)

    );

    favouriteCount.textContent =
        favouriteEvents.length;

    if (favouriteEvents.length === 0) {

        favouriteList.innerHTML = `

            <div class="empty-message">

                <h2>♡</h2>

                <p>No favourite events yet.</p>

                <p>
                    Tap the heart icon on an event
                    to save it here.
                </p>

            </div>

        `;

        return;

    }

    favouriteEvents.forEach(event => {

        favouriteList.appendChild(

            createEventCard(event, true)

        );

    });

}


// Show Event Details

function showEventDetails(eventId) {

    const event = events.find(item =>

        String(item.eventId) ===
        String(eventId)

    );

    if (!event) {

        showToast("Event not found");

        return;

    }

    if (currentPage !== "detail") {

        previousPage = currentPage;

    }

    selectedEventId = eventId;

    changePage("detail");

    const details =
        document.getElementById("eventDetails");

    details.innerHTML = `

        <article class="detail-card">

            <h2>
                ${escapeHTML(event.eventName)}
            </h2>

            <p>

                <strong>Date:</strong>

                ${escapeHTML(event.eventDate)}

            </p>

            <p>

                <strong>Organiser:</strong>

                ${escapeHTML(event.organiser)}

            </p>

            <p>

                <strong>Location:</strong>

                ${escapeHTML(event.location)}

            </p>

            <hr>

            <h3>Description</h3>

            <p class="description">

                ${escapeHTML(

                    event.description ||
                    "No description available."

                )}

            </p>

        </article>

    `;

    updateDetailFavouriteButton();

    renderSessions(eventId);

}


// Update favourite button in details

function updateDetailFavouriteButton() {

    const button = document.getElementById(

        "btnDetailFavourite"

    );

    const selected =
        isFavourite(selectedEventId);

    button.classList.toggle(

        "selected",

        selected

    );

    button.textContent = selected

        ? "♥ Remove from Favourites"

        : "♡ Add to Favourites";

}


// Toggle selected event

function toggleSelectedFavourite() {

    if (selectedEventId !== null) {

        toggleFavourite(selectedEventId);

    }

}


// Display Sessions

function renderSessions(eventId) {

    const sessionList =
        document.getElementById("sessionList");

    const eventSessions =
        getEventSessions(eventId);

    eventSessions.sort((a, b) =>

        String(a.sessionTime ?? "")

            .localeCompare(

                String(b.sessionTime ?? "")

            )

    );

    sessionList.innerHTML = "";

    if (eventSessions.length === 0) {

        sessionList.innerHTML = `

            <div class="empty-message">

                No sessions available.

            </div>

        `;

        return;

    }

    eventSessions.forEach(session => {

        const card =
            document.createElement("article");

        card.className = "session-card";

        card.innerHTML = `

            <h3>

                ${escapeHTML(session.sessionName)}

            </h3>

            <p class="session-time">

                Time:
                ${escapeHTML(session.sessionTime)}

            </p>

            <p>

                Speaker:
                ${escapeHTML(session.speaker)}

            </p>

            <p>

                Room:
                ${escapeHTML(session.room)}

            </p>

            <p>

                Type:
                ${escapeHTML(session.sessionType)}

            </p>

            <p class="description">

                ${escapeHTML(session.description)}

            </p>

        `;

        sessionList.appendChild(card);

    });

}


// Back from details

function backFromDetails() {

    if (previousPage === "favourites") {

        showFavourites();

    } else {

        showHome();

    }

}


// Android Back Button

function handleBack() {

    if (currentPage === "detail") {

        backFromDetails();

        return true;

    }

    if (currentPage === "favourites") {

        showHome();

        return true;

    }

    return false;

}


// Start Application

document.addEventListener(

    "DOMContentLoaded",

    () => {

        loadFavourites();

        updateStatistics();

        document.getElementById(

            "searchName"

        ).addEventListener(

            "input",

            searchEvents

        );

        document.getElementById(

            "searchDate"

        ).addEventListener(

            "change",

            searchEvents

        );

        loadData();

    }

);
