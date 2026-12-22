(ns broken
  (:require
   ["react-aria-components" :refer [Button Input Label Select SelectValue TextField]]
   [reagent.dom.client :as rdc]))

(defn form []
  [:form
   [:> TextField {:on-change (fn [e] (js/console.log (.-target e)))}
    [:> Label "Name"]
    [:> Input]]
   [:> Button {:on-pres #(js/console.log "hi")} "Greet"]
   [:> Button {:class-name (fn [^js state] (if (.-isPresed state) "a" "b"))} "Styled"]
   [:> Select
    [:> Button
     [:> SelectValue {:className "x"}
      (fn [^js state] (.-selectedTxt state))]]]])

(defn init []
  (let [root (rdc/create-root (js/document.getElementById "app"))]
    (rdc/render root [form])))
