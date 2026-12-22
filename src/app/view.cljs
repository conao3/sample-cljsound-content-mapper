(ns app.view
  (:require
   ["react-aria-components" :refer [Button Input Label ListBox ListBoxItem
                                    Popover Select SelectValue TextField]]
   [reagent.core :as r]
   [reagent.dom.client :as rdc]))

(def greetings
  {"en" "Hello"
   "fr" "Bonjour"
   "de" "Hallo"})

(defonce state
  (r/atom {:name "" :language "en" :message nil}))

(defn name-field [value]
  [:> TextField (cond-> {:value value
                         :on-change (fn [text] (swap! state assoc :name (.trimStart text)))}
                  (= "" value) (assoc :is-required true))
   [:> Label "Name"]
   [:> Input {:placeholder "Ada Lovelace"}]])

(defn language-select [value]
  [:> Select {:value value
              :on-change (fn [k] (swap! state assoc :language k))}
   [:> Label "Language"]
   [:> Button
    [:> SelectValue {:class-name "select-value"}
     (fn [^js state]
       (if (.-isPlaceholder state) "Choose a language" (.-selectedText state)))]]
   [:> Popover {:placement "bottom start"}
    [:> ListBox
     [:> ListBoxItem {:id "en"} "English"]
     [:> ListBoxItem {:id "fr"} "French"]
     [:> ListBoxItem {:id "de"} "German"]]]])

(defn submit-button [props label]
  [:> Button (assoc props
                    :class-name (fn [^js state]
                                  (if (.-isPressed state) "button pressed" "button")))
   label])

(defn greet! []
  (let [{:keys [name language]} @state]
    (swap! state assoc :message (str (get greetings language) ", " name "!"))))

(defn app []
  (let [{:keys [name language message]} @state]
    [:main
     [name-field name]
     [language-select language]
     [submit-button {:is-disabled (= "" name) :on-press greet!} "Greet"]
     (when message [:p {:role "status"} message])
     ; The page that embeds this app defines APP_VERSION, so TypeScript has no type for it.
     ; @cljsound-ts-ignore
     [:footer "Version " (or js/window.APP_VERSION "dev")]]))

(defn init []
  (let [root (rdc/create-root (js/document.getElementById "app"))]
    (rdc/render root [app])))
