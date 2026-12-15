# Chotilsko Weather – Android widget

Projekt widgetu počasí pro Samsung Galaxy S23. Data bere z Open-Meteo (bez API klíče), lokalita je nastavena na oblast Chotilska. Klepnutím na widget se přepíná vzhled a zároveň se obnoví počasí.

## Jak získat APK bez programování (přes GitHub)

1. Otevři https://github.com a přihlas se nebo si zdarma vytvoř účet.
2. Vpravo nahoře klepni na **+ → New repository**. Název dej `ChotilskoWeather`, nastav **Public** nebo **Private** a potvrď **Create repository**.
3. V novém repozitáři zvol **Add file → Upload files**.
4. Rozbal ZIP projektu v telefonu nebo počítači a nahraj **všechny soubory a složky uvnitř** (musí se nahrát i skrytá složka `.github`). Potom potvrď **Commit changes**.
5. Otevři nahoře kartu **Actions**. Pokud se zobrazí dotaz na povolení workflow, potvrď jej. Vyber **Build Chotilsko Weather APK** a klepni na **Run workflow → Run workflow**.
6. Počkej, až běh zezelená. Otevři dokončený běh a dole v části **Artifacts** stáhni `ChotilskoWeather-APK`. Rozbal stažený ZIP – uvnitř je soubor `app-debug.apk`.
7. Pošli APK do Samsungu S23, otevři ho a povol instalaci z daného zdroje, pokud se telefon zeptá. Po instalaci podrž prst na ploše → **Widgety** → **Chotilsko Weather** a přidej widget.

## Co je v projektu

- Počasí, pocitová teplota, vlhkost a vítr.
- Čtyři barevné varianty widgetu; klepnutím na widget se mezi nimi přepíná.
- Automatické obnovení přes Android WorkManager.

## Důležité omezení aktualizací

Android nepovoluje běžnému widgetu spolehlivě vynutit automatickou aktualizaci každých 10 minut. WorkManager má minimální periodický interval 15 minut a systém může aktualizaci ještě odložit kvůli úspoře baterie. Klepnutí na widget vyvolá okamžité načtení.

## Technické

Jde o zdrojový projekt s připraveným GitHub Actions workflow. APK se sestaví na GitHubu; v tomto ZIPu samotné APK ještě není.
