(ns url-shortener.db
  (:require [korma.core :refer :all]
            [korma.db :refer [defdb]])
  (:import [java.sql Connection DriverManager]))

(defdb db {:subprotocol "sqlite"
           :subname "url_shortener.db"})

(defentity urls
  (table :urls)
  (entity-fields :id :short_url :normal_url))

(defn init-db []
  (let [conn (.getConnection (DriverManager/getConnection "jdbc:sqlite:url_shortener.db"))]
    (try
      (let [stmt (.createStatement conn)]
        (.execute stmt "CREATE TABLE IF NOT EXISTS urls (id INTEGER PRIMARY KEY AUTOINCREMENT, short_url TEXT UNIQUE, normal_url TEXT)"))
      (finally (.close conn)))))


(defn create-url [short-url normal-url]
  (insert urls
          (values {:short_url short-url :normal_url normal-url})))

(defn get-by-short [short-url]
  (first (select urls
                 (where {:short_url short-url}))))

(defn update-url [short-url new-normal-url]
  (update urls
          (set-fields {:normal_url new-normal-url})
          (where {:short_url short-url})))

(defn delete-url [short-url]
  (delete urls
          (where {:short_url short-url})))