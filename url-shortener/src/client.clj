(ns url-shortener.cli
  (:require [clj-http.client :as client]
            [clojure.string :as str])
  (:gen-class))

(def server-host "http://localhost:8080")

(defn create-short-url [normal-url]
  (try
    (let [response (client/post server-host {:body normal-url})]
      (:body response))
    (catch Exception e
      "Ошибка соединения")))

(defn get-normal-url [short-url]
  (try
    (let [response (client/get (str server-host "/" short-url))]
      (:body response))
    (catch Exception e
      (if (= (.getStatusCode (.getResponse e)) 404)
        "Ошибка"
        "Ошибка соединения"))))

(defn update-url [short-url normal-url]
  (try
    (let [url (str server-host "/" short-url "/" normal-url)
          response (client/put url)]
      (:body response))
    (catch Exception e
      (if (= (.getStatusCode (.getResponse e)) 404)
        "Ошибка"
        "Ошибка соединения"))))

(defn delete-url [short-url]
  (try
    (let [response (client/delete (str server-host "/" short-url))]
      (:body response))
    (catch Exception e
      (if (= (.getStatusCode (.getResponse e)) 404)
        "Ошибка"
        "Ошибка соединения"))))


(defn print-menu []
  (println "\nURL Shortener")
  (println "1. Создать")
  (println "2. Показать")
  (println "3. Изменить")
  (println "4. Удалить")
  (println "5. Выйти")
  (print "Выберите действие: ")
  (flush))

(defn read-line-prompt [prompt]
  (println prompt)
  (print "  > ")
  (flush)
  (read-line))

(defn handle-create []
  (let [url (read-line-prompt "Введите обычный URL для сокращения:")]
    (println "\nОтправка запроса")
    (let [result (create-short-url url)]
      (println (str "Ответ: " result)))))

(defn handle-show []
  (let [short (read-line-prompt "Введите короткий URL:")]
    (println "\nОтправка запроса")
    (let [result (get-normal-url short)]
      (println (str "Ответ: " result)))))

(defn handle-update []
  (let [input (read-line-prompt "Введите короткий URL и обычный URL через пробел:")]
    (let [parts (str/split input #" " 2)]
      (if (= (count parts) 2)
        (do
          (println "\nОтправка запроса")
          (let [result (update-url (first parts) (second parts))]
            (println (str "Ответ: " result))))
        (println "Ошибка ввода. Формат: <короткий> <обычный>")))))

(defn handle-delete []
  (let [short (read-line-prompt "Введите короткий URL:")]
    (println "\nОтправка запроса")
    (let [result (delete-url short)]
      (println (str "Ответ: " result)))))

(defn -main [& args]
  (if (= (first args) "server")
    (do
      (require '[url-shortener.server])
      (let [port (if (second args) (Integer/parseInt (second args)) 8080)]
        ((resolve 'url-shortener.server/start-server) port)
        @(promise)))
    
    (loop []
      (print-menu)
      (let [choice (read-line)]
        (case choice
          "1" (handle-create)
          "2" (handle-show)
          "3" (handle-update)
          "4" (handle-delete)
          "5" (println "Выход")
          (println "Неверный выбор"))
        (if (not= choice "5")
          (recur))))))