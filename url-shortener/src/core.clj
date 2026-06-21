(ns url-shortener.core
  (:gen-class))

(defn -main [& args]
  (apply url-shortener.cli/-main args))