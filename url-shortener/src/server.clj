(ns url-shortener.server
  (:require [ring.util.response :as resp]
            [clojure.string :as str]
            [url-shortener.db :as db])
  (:import [java.util UUID]))

(defn generate-short-url []
  (subs (str (UUID/randomUUID)) 0 8))

(defn handler [request]
  (let [method (:request-method request)
        uri (:uri request)]
    
    (cond
      (= method :post)
      (let [body (slurp (:body request))
            normal-url (str/trim body)
            short-url (generate-short-url)]
        (if (and (seq normal-url) (not (db/get-by-short short-url)))
          (do
            (db/create-url short-url normal-url)
            (-> (resp/response short-url)
                (resp/status 201)))
          (-> (resp/response "Error creating URL")
              (resp/status 500))))

      (= method :get)
      (let [short-url (subs uri 1)]
        (if-let [record (db/get-by-short short-url)]
          (-> (resp/response (:normal_url record))
              (resp/status 200))
          (-> (resp/response "Ошибка")
              (resp/status 404))))

      (= method :put)
      (let [path (subs uri 1)
            parts (str/split path #"/" 2)]
        (if (= (count parts) 2)
          (let [short-url (first parts)
                new-normal-url (second parts)]
            (if (db/get-by-short short-url)
              (do
                (db/update-url short-url new-normal-url)
                (-> (resp/response "OK")
                    (resp/status 200)))
              (-> (resp/response "Ошибка")
                  (resp/status 404))))
          (-> (resp/response "Invalid format")
              (resp/status 400))))


      (= method :delete)
      (let [short-url (subs uri 1)]
        (if (db/get-by-short short-url)
          (do
            (db/delete-url short-url)
            (-> (resp/response "OK")
                (resp/status 200)))
          (-> (resp/response "Ошибка")
              (resp/status 404))))

      :else
      (-> (resp/response "Not Found")
          (resp/status 404)))))

(defn start-server [port]
  (db/init-db)
  (println (str "Server starting on port " port))
  (run-jetty #'handler {:port port :join? false}))

(require '[ring.adapter.jetty :refer [run-jetty]])