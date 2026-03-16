package com.dailylog

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.EnableAsync

@SpringBootApplication
@EnableScheduling
@EnableAsync
class DailyLogApplication

fun main(args: Array<String>) {
    runApplication<DailyLogApplication>(*args)
}

