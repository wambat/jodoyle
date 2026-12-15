(require
  '[figwheel.main :as figwheel]
  '[dynadoc.core :as dynadoc])

(dynadoc/start {:port 5000
                :exclusions '#{jodoyle.core/parse}})

(figwheel/-main "--build" "docs")
