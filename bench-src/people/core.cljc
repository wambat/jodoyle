(ns people.core
  (:require [inputs :as inputs]))

(def next-eid (volatile! 0))

(defn random-man
  ([] (random-man rand-int))
  ([draw]
   ;; Bind in sequence since map literal evaluation order varies by runtime.
   (let [pick (fn [v] (nth v (draw (count v))))
         id (str (vswap! next-eid inc))
         first-name (pick ["Ivan" "Petr" "Sergei" "Oleg" "Yuri" "Dmitry" "Fedor" "Denis"])
         last-name (pick ["Ivanov" "Petrov" "Sidorov" "Kovalev" "Kuznetsov" "Voronoi"])
         aliases (vec (repeatedly (draw 10)
                        #(pick ["A. C. Q. W." "A. J. Finn" "A.A. Fair" "Aapeli"
                                "Aaron Wolfe" "Abigail Van Buren" "Jeanne Phillips"
                                "Abram Tertz" "Abu Nuwas" "Acton Bell" "Adunis"])))
         sex (pick [:male :female])
         age (draw 100)
         salary (draw 100000)]
     {:db/id id ::name first-name ::last-name last-name ::alias aliases
      ::sex sex ::age age ::salary salary})))

(def people (let [draw (inputs/generator 42)] (repeatedly #(random-man draw))))

(def people20k (inputs/permute (take 20000 people)))
