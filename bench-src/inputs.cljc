(ns inputs)

;; Park–Miller generator, shared by both runtimes.
(defn- step [x]
  ;; Schrage's method keeps intermediate products within signed 32 bits.
  (let [t (- (* 16807 (rem x 127773)) (* 2836 (quot x 127773)))]
    (if (pos? t) t (+ t 2147483647))))

(defn generator [seed]
  (let [state (volatile! seed)]
    (fn [n] (rem (vswap! state step) n))))

(defn permute [xs]
  (let [draw (generator 73)]
    (loop [v (vec xs) i (dec (count xs))]
      (if (pos? i)
        (let [j (draw (inc i))]
          (recur (assoc v i (nth v j) j (nth v i)) (dec i)))
        v))))
