package com.shipmonk.testingday;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//TODO
// Tak je to trosku nababrany a do produkce to ma hoden daleko tak to berte s rezervou
// Fixer api neni moc, pocitam ze vsechny hodnoty krome dneska sou fixni (pro dnesni hodnoty invalidace cache). To
// api se uplne nechova podle docu, ale rek bych ze pro dnesni den (v UTC) vraci "okamzitou" pro zbytek do minulosti
// je to uz asi konstatni
// Odhadem muze bejt treba 10 milionu zaznamu (zalezi na produkcni realite) v exchangeRates tabulce. Pro postgress asi
// porad OK (jinak by byl asi treba partioning nebo mazani dele nepouzitich zaznamu)
// pro UUID je pouzity UUID7 (index friendly varianta)
// vynechal sem security, logging, resiliency, hibernate atd. abych u toho nestravil tejden
// Error handling tam moc neni, jenom nastrel jak bezne resim.
// jinak by to melo bejt funkcni. Pro live test si vymente API key v configu za svoje (maj jenom 100 reqeuestu per
// month)
// Testy sou jenom tak aby tam tam naky byly, nepokrejvaj vse a psal to hlavne agent :-)
// Nejosu oreseny vsechny pripady atd. (fixer vraci i nakej status v body tak ten nekotroluju, nekontroluju na
// vstupu jestli je poslany datum do minulosti a necham to validovat fixer atd.)
// neni to poradne otestovany tak je mozny, ze to nekde chcipne na nakym nullu nebo tak (ale snad ne a pro zakladni
// scenare by to melo fungovat
// Integracni testy pozuivaj testcontainers pro postgres takze je treba docker deamon
@SpringBootApplication
public class TestingdayExchangeRatesApplication {
    static void main(String[] args) {
        SpringApplication.run(TestingdayExchangeRatesApplication.class, args);
    }
}
