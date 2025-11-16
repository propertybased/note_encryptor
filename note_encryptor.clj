
(ns note-encryptor
  (:require [clojure.string :as str])
  (:import (javax.crypto Cipher KeyGenerator SecretKey)
           (javax.crypto.spec SecretKeySpec)
           (java.util Base64)))

(defn generate-key []
  (let [kg (KeyGenerator/getInstance "AES")]
    (.init kg 128)
    (.encodeToString (Base64/getEncoder) (.getEncoded (.generateKey kg)))))

(defn encrypt [text key-str]
  (let [key-bytes (.decode (Base64/getDecoder) key-str)
        key (SecretKeySpec. key-bytes "AES")
        cipher (doto (Cipher/getInstance "AES") (.init Cipher/ENCRYPT_MODE key))
        encrypted (.doFinal cipher (.getBytes text "UTF-8"))]
    (.encodeToString (Base64/getEncoder) encrypted)))

(defn decrypt [encrypted key-str]
  (let [key-bytes (.decode (Base64/getDecoder) key-str)
        key (SecretKeySpec. key-bytes "AES")
        cipher (doto (Cipher/getInstance "AES") (.init Cipher/DECRYPT_MODE key))
        decoded (.decode (Base64/getDecoder) encrypted)
        decrypted (.doFinal cipher decoded)]
    (String. decrypted "UTF-8")))

;; Пример использования
(def secret-key (generate-key))
(def note "Секретная заметка: пароль 12345")
(def encrypted (encrypt note secret-key))
(println "Зашифровано:" encrypted)
(println "Расшифровано:" (decrypt encrypted secret-key))
