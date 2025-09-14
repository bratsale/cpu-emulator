; Početne aritmetičke i logičke operacije
MOV R0 5
MOV R1 10
ADD R0 R1     ; R0 = 15
SUB R1 R0     ; R1 = -5
MUL R0 R0     ; R0 = 225
DIV R0 R1     ; R0 = -45
AND R0 R1
OR R0 R1
XOR R0 R1
NOT R1

; Testiranje CMP i JE (Jump if Equal)
MOV R2 100        ; Uporedi 100 sa 100 -> jednaki
CMP R2 R2
JE 14             ; Skoči na instr 14, gde je MOV R3 1

; Ako nije skočilo, ova linija će se izvršiti (ne bi smjela al aj ga znaj)
MOV R3 999

; Linija 14, ovo se izvršava ako je JE uspio
MOV R3 1          ; Ako je JE uspio, ovo se izvršava

; Testiranje JNE (Jump if Not Equal)
MOV R3 999        ; Ova linija ne bi smela da se izvrši ako je JNE uspjelo
CMP R0 R1         ; -45 != -5 → true
JNE 19            ; Treba da skoči na liniju 19, gde je MOV R3 2

; <-- Ako nije JNE, ovo se izvršava
MOV R3 999

; Linija 19, ovo se izvršava ako je JNE uspio
MOV R3 2

; Testiranje JGE (Jump if Greater or Equal)
MOV R0 5
MOV R1 3
CMP R0 R1         ; 5 > 3
JGE 25            ; Skoči na liniju 25, gde je MOV R3 3

MOV R3 999

; Linija 40, ovo se izvršava ako je JGE uspio
MOV R3 3

; Testiranje JL (Jump if Less)
MOV R0 2
MOV R1 3
CMP R0 R1         ; 2 < 3
JL 31             ; Skoči na liniju 31, gde je MOV R3 4

MOV R3 999

; Linija 50, ovo se izvršava ako je JL uspio
MOV R3 4

; Neposredni bezuslovni skok
JMP 34            ; Skoči na liniju 34, gde je MOV R3 5
MOV R3 999        ; Ne smije se izvršiti

; Linija 34
MOV R3 5           ; Ovo se izvršava nakon što je izvršen JMP

; I/O test
IN R1
ADD R1 R1
OUT R1

; Test operacija s literalima
ADD R1 1         ; R1 = 11
SUB R1 5         ; R1 = 6
MUL R1 2         ; R1 = 12
DIV R1 3         ; R1 = 4

; Test memorijskog adresiranja
MOV [100] 42       ; Direktno piše 42 u memoriju na adresu 100
MOV R1 [100]       ; Učitava vrijednost iz adrese 100 u R1
MOV R2 200
MOV [R2] R1        ; Indirektno piše R1 u memoriju na adresu sadržanu u R2
MOV R3 [R2]        ; Indirektno čita iz adrese u R2
OUT R3

; Test nevažeće memorijske adrese
;MOV [8223372036854775805] 42  ; Takođe validna adresa
;MOV [-1] 42           ; Pokušaj upisivanja na nevažeću adresu
;MOV R1 [-1]           ; Pokušaj čitanja sa nevažeće adrese
;OUT R1

; Test overflow-a na registrima
MOV R0 9223372036854775807   ; Najveći mogući broj za 64-bitni registar
ADD R0 1                     ; Pokušaj dodavanja 1 (trebalo bi da dođe do overflow-a)
OUT R0

HALT

; 3.5. manje više radi kako treba, gotov projekat
; TODO: provjeriti za 2^63-1 zašto neće, exception za nevažeće adrese da li prekida program ili preskače, I/O da li treba direktno na adresu (IN [100] 10, OUT [100] itd)
; TODO: odraditi provjeru za overflow kasnije