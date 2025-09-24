package br.imd.ufrn.newsapp

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class User( val username: String? = null,
                 val email: String? = null,
                 val password: String? = null ){}