package com.example.photonoteapp.db

import com.example.photonoteapp.models.User

interface MyDbInterface {
    fun addUser(user: User)
    fun getUser():List<User>
}