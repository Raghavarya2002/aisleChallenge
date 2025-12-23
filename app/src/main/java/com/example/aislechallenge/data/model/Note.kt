package com.example.aislechallenge.data.model

data class Note(
    val likes: Likes? = null,
    val invites: Invites? = null
)

data class Likes(
    val profiles: List<Profile>? = null,
    val can_see_profile: Boolean? = null,
    val likes_received_count: Int? = null
)

data class Invites(
    val profiles: List<InviteProfile>? = null,
    val totalPages: Int? = null,
    val pending_invitations_count: Int? = null
)

data class Profile(
    val first_name: String? = null,
    val avatar: String? = null
)

data class InviteProfile(
    val first_name: String? = null,
    val avatar: String? = null,
    val general_information: GeneralInfo? = null,
    val photos: List<Photo>? = null
)

data class GeneralInfo(
    val first_name: String? = null,
    val age: Int? = null
)

data class Photo(
    val photo: String? = null,
    val photo_id: Int? = null,
    val selected: Boolean? = null,
    val status: String? = null
)

