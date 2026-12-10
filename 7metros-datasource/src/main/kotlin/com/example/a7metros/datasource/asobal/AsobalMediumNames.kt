package com.example.a7metros.datasource.asobal

// The site exposes no shorter team name anywhere in its markup - both the club menu's
// alt and title attributes carry the same full sponsor name - so this one-or-two-word
// name per club code is curated by hand, for compact display (e.g. a match list row).
internal val ASOBAL_MEDIUM_NAMES: Map<String, String> = mapOf(
    "BID" to "Bidasoa",
    "BAR" to "Barça",
    "ATV" to "At. Valladolid",
    "LOG" to "Logroño",
    "TLV" to "Torrelavega",
    "GRA" to "Granollers",
    "CAS" to "Ciudad Real",
    "ADE" to "Ademar",
    "SEV" to "Sevilla",
    "CQN" to "Cuenca",
    "EON" to "Alicante",
    "PSG" to "Puerto Sagunto",
    "VDA" to "Aranda",
    "PGE" to "Puente Genil",
    "NAV" to "Nava",
    "CNG" to "Cangas",
)
