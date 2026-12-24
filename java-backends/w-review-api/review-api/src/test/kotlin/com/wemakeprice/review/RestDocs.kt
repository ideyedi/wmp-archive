package com.wemakeprice.review

import org.springframework.restdocs.snippet.AbstractDescriptor
import org.springframework.restdocs.snippet.Attributes

fun <T : AbstractDescriptor<T>> AbstractDescriptor<T>.version(version: String): T {
    return this.attributes(Attributes.key("version").value(version))
}

fun <T : AbstractDescriptor<T>> AbstractDescriptor<T>.isNew(isNew: Boolean): T {
    return this.attributes(Attributes.key("isNew").value(isNew))
}