(ns comparison
  (:require [inputs :as inputs]
            [simple.odoyle :as simple]
            [dungeon-crawler.move :as move]
            [dungeon-crawler.odoyle :as dungeon]
            [todos.odoyle :as todos]
            [todos.odoyle-alt :as alt]
            [jodoyle.core :as o]
            [people.odoyle :as people]))

(defn now []
  #?(:jank (cpp/jank.runtime.current_time)
     :clj (System/nanoTime)))

(defn measure [label f check expected]
  (let [samples
        (mapv (fn [i]
                (let [start (now)
                      result (f)
                      ms (/ (- (now) start) 1000000.0)
                      actual (check result)]
                  (println label i ms actual)
                  (when-not (= expected actual)
                    (throw (ex-info "Unexpected benchmark result"
                                    {:case label :expected expected :actual actual})))
                  ms))
              (range 5))]
    (println label :median-ms (second (sort (drop 2 samples))))))

(defn -main [& args]
  (measure :simple #(simple/run 10000)
           #(count (o/query-all % :simple.odoyle/num-conds-and-facts)) 3)
  (measure :dungeon #(binding [move/*draw* (inputs/generator 42)] (dungeon/run 100))
           #(count (o/query-all % :dungeon-crawler.odoyle/entity)) 31)
  (measure :people
           #(loop [i 1]
              (let [r (people/run)]
                (if (= i 1000) r (recur (inc i)))))
           count 1289)
  (measure :todos #(todos/run 5000) #(count (:text (todos/query %))) 4791)
  (measure :todos-alt #(alt/run 5000) #(count (:text (alt/query %))) 4791))
