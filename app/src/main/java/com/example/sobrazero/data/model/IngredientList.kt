package com.example.sobrazero.data.model

import com.example.sobrazero.R

object IngredientList {
    val all: List<Ingredient> = listOf(
        // Laticínios e ovos
        Ingredient("leite", R.string.ingredient_leite, listOf("leite", "milk"), listOf("en:milks")),
        Ingredient("ovos", R.string.ingredient_ovos, listOf("ovos", "ovo", "eggs"), listOf("en:eggs", "en:chicken-eggs")),
        Ingredient("manteiga", R.string.ingredient_manteiga, listOf("manteiga", "butter"), listOf("en:butters")),
        Ingredient("natas", R.string.ingredient_natas, listOf("natas", "nata"), listOf("en:creams")),
        Ingredient("queijo", R.string.ingredient_queijo, listOf("queijo", "cheese"), listOf("en:cheeses")),
        Ingredient("iogurte", R.string.ingredient_iogurte, listOf("iogurte", "iogurtes", "yogurt"), listOf("en:yogurts")),
        Ingredient("mozzarella", R.string.ingredient_mozzarella, listOf("mozzarella", "mozarela", "queijo mozzarella"), listOf("en:mozzarella")),
        Ingredient("queijo_fresco", R.string.ingredient_queijo_fresco, listOf("queijo fresco"), listOf("en:fresh-cheeses")),
        Ingredient("requeijao", R.string.ingredient_requeijao, listOf("requeijao", "cottage"), listOf("en:cottage-cheeses")),
        Ingredient("leite_condensado", R.string.ingredient_leite_condensado, listOf("leite condensado"), listOf("en:condensed-milks")),
        Ingredient("bebida_vegetal", R.string.ingredient_bebida_vegetal, listOf("bebida vegetal", "bebida de aveia", "bebida de soja", "bebida de amendoa", "bebida de arroz"), listOf("en:plant-based-milk-alternatives", "en:oat-based-drinks")),
        Ingredient("parmesao", R.string.ingredient_parmesao, listOf("parmesao", "queijo parmesao", "grana padano", "parmigiano"), listOf("en:parmigiano-reggiano", "en:grana-padano")),
        Ingredient("queijo_cabra", R.string.ingredient_queijo_cabra, listOf("queijo de cabra"), listOf("en:goat-cheeses")),
        Ingredient("mascarpone", R.string.ingredient_mascarpone, listOf("mascarpone"), listOf("en:mascarpone")),
        Ingredient("ricota", R.string.ingredient_ricota, listOf("ricota", "ricotta"), listOf("en:ricotta")),
        Ingredient("margarina", R.string.ingredient_margarina, listOf("margarina", "creme vegetal"), listOf("en:margarines")),
        Ingredient("kefir", R.string.ingredient_kefir, listOf("kefir"), listOf("en:kefir")),
        Ingredient("natas_vegetais", R.string.ingredient_natas_vegetais, listOf("natas vegetais", "natas de soja", "natas de aveia"), listOf("en:plant-based-creams-for-cooking", "en:plant-based-creams")),
        Ingredient("leite_coco", R.string.ingredient_leite_coco, listOf("leite de coco"), listOf("en:coconut-milks")),

        // Mercearia
        Ingredient("farinha", R.string.ingredient_farinha, listOf("farinha", "flour"), listOf("en:flours", "en:wheat-flours")),
        Ingredient("acucar", R.string.ingredient_acucar, listOf("acucar", "sugar"), listOf("en:sugars")),
        Ingredient("sal", R.string.ingredient_sal, listOf("sal", "salt"), listOf("en:salts")),
        Ingredient("azeite", R.string.ingredient_azeite, listOf("azeite"), listOf("en:olive-oils", "en:extra-virgin-olive-oils")),
        Ingredient("oleo", R.string.ingredient_oleo, listOf("oleo"), listOf("en:vegetable-oils", "en:sunflower-oils")),
        Ingredient("arroz", R.string.ingredient_arroz, listOf("arroz", "rice"), listOf("en:rices")),
        Ingredient("massa", R.string.ingredient_massa, listOf("massa", "esparguete", "spaghetti", "penne", "fusilli", "macarrao"), listOf("en:pastas")),
        Ingredient("feijao", R.string.ingredient_feijao, listOf("feijao"), listOf("en:beans", "en:common-beans", "en:white-beans")),
        Ingredient("grao", R.string.ingredient_grao, listOf("grao"), listOf("en:chickpeas")),
        Ingredient("chocolate", R.string.ingredient_chocolate, listOf("chocolate"), listOf("en:chocolates")),
        Ingredient("pao", R.string.ingredient_pao, listOf("pao", "bread"), listOf("en:breads")),
        Ingredient("lentilhas", R.string.ingredient_lentilhas, listOf("lentilhas", "lentilha"), listOf("en:lentils")),
        Ingredient("ervilhas", R.string.ingredient_ervilhas, listOf("ervilhas", "ervilha"), listOf("en:peas", "en:green-peas")),
        Ingredient("milho", R.string.ingredient_milho, listOf("milho", "corn"), listOf("en:sweet-corn")),
        Ingredient("aveia", R.string.ingredient_aveia, listOf("aveia", "flocos de aveia", "oats"), listOf("en:rolled-oats")),
        Ingredient("cereais", R.string.ingredient_cereais, listOf("cereais", "corn flakes", "granola", "muesli"), listOf("en:breakfast-cereals")),
        Ingredient("bolachas", R.string.ingredient_bolachas, listOf("bolachas", "bolacha", "biscoitos"), listOf("en:biscuits")),
        Ingredient("pao_ralado", R.string.ingredient_pao_ralado, listOf("pao ralado", "panko"), listOf("en:bread-crumbs", "en:panko")),
        Ingredient("fermento", R.string.ingredient_fermento, listOf("fermento"), listOf("en:baking-powders", "en:yeast")),
        Ingredient("cacau", R.string.ingredient_cacau, listOf("cacau"), listOf("en:cocoa-powders", "en:cocoa-and-chocolate-powders")),
        Ingredient("mel", R.string.ingredient_mel, listOf("mel", "honey"), listOf("en:honeys")),
        Ingredient("compota", R.string.ingredient_compota, listOf("compota", "jam"), listOf("en:jams")),
        Ingredient("quinoa", R.string.ingredient_quinoa, listOf("quinoa"), listOf("en:quinoa")),
        Ingredient("cafe", R.string.ingredient_cafe, listOf("cafe", "coffee"), listOf("en:coffees")),
        Ingredient("cha", R.string.ingredient_cha, listOf("cha", "tea"), listOf("en:teas")),
        Ingredient("farinha_milho", R.string.ingredient_farinha_milho, listOf("farinha de milho"), listOf()),
        Ingredient("amido_milho", R.string.ingredient_amido_milho, listOf("amido de milho", "maizena"), listOf("en:corn-starch")),
        Ingredient("acucar_mascavado", R.string.ingredient_acucar_mascavado, listOf("acucar mascavado", "acucar amarelo"), listOf("en:brown-sugars")),
        Ingredient("baunilha", R.string.ingredient_baunilha, listOf("baunilha", "extrato de baunilha", "acucar baunilhado"), listOf("en:vanilla", "en:vanilla-sugars")),
        Ingredient("gelatina", R.string.ingredient_gelatina, listOf("gelatina", "folhas de gelatina"), listOf("en:gelatin")),
        Ingredient("pure_batata", R.string.ingredient_pure_batata, listOf("pure de batata", "flocos de batata"), listOf("en:instant-mashed-potatoes")),
        Ingredient("pao_forma", R.string.ingredient_pao_forma, listOf("pao de forma"), listOf("en:sliced-breads")),
        Ingredient("tortilhas", R.string.ingredient_tortilhas, listOf("tortilhas", "tortilha", "wraps", "wrap"), listOf("en:tortillas", "en:wraps")),
        Ingredient("tostas", R.string.ingredient_tostas, listOf("tostas", "tosta"), listOf("en:rusks")),
        Ingredient("noodles", R.string.ingredient_noodles, listOf("noodles", "massa chinesa", "massa instantanea"), listOf("en:noodles")),
        Ingredient("cuscuz", R.string.ingredient_cuscuz, listOf("cuscuz", "couscous", "semola"), listOf("en:durum-wheat-semolinas")),
        Ingredient("bulgur", R.string.ingredient_bulgur, listOf("bulgur"), listOf("en:bulgur")),
        Ingredient("sementes_chia", R.string.ingredient_sementes_chia, listOf("chia", "sementes de chia"), listOf("en:chia")),
        Ingredient("sementes_girassol", R.string.ingredient_sementes_girassol, listOf("sementes de girassol", "pevides de girassol"), listOf("en:sunflower-seeds")),
        Ingredient("sementes_sesamo", R.string.ingredient_sementes_sesamo, listOf("sesamo", "sementes de sesamo"), listOf("en:sesame")),
        Ingredient("passas", R.string.ingredient_passas, listOf("passas", "uvas passas"), listOf("en:raisins")),
        Ingredient("tamaras", R.string.ingredient_tamaras, listOf("tamaras", "tamara"), listOf("en:dates")),
        Ingredient("manteiga_amendoim", R.string.ingredient_manteiga_amendoim, listOf("manteiga de amendoim", "creme de amendoim"), listOf("en:peanut-butters")),
        Ingredient("creme_barrar", R.string.ingredient_creme_barrar, listOf("creme de cacau", "creme de avelas", "creme de barrar", "nutella", "tulicreme"), listOf("en:cocoa-and-hazelnuts-spreads", "en:hazelnut-spreads")),
        Ingredient("marmelada", R.string.ingredient_marmelada, listOf("marmelada"), listOf("en:quince-jams")),
        Ingredient("sumo_laranja", R.string.ingredient_sumo_laranja, listOf("sumo de laranja"), listOf("en:orange-juices")),
        Ingredient("sumo", R.string.ingredient_sumo, listOf("sumo", "nectar", "sumos"), listOf("en:fruit-juices")),
        Ingredient("vinho", R.string.ingredient_vinho, listOf("vinho"), listOf("en:wines")),
        Ingredient("cerveja", R.string.ingredient_cerveja, listOf("cerveja", "beer"), listOf("en:beers")),

        // Molhos e temperos
        Ingredient("molho_tomate", R.string.ingredient_molho_tomate, listOf("molho de tomate"), listOf("en:tomato-sauces")),
        Ingredient("ketchup", R.string.ingredient_ketchup, listOf("ketchup"), listOf("en:ketchup")),
        Ingredient("maionese", R.string.ingredient_maionese, listOf("maionese", "mayonnaise"), listOf("en:mayonnaises")),
        Ingredient("mostarda", R.string.ingredient_mostarda, listOf("mostarda", "mustard"), listOf("en:mustards")),
        Ingredient("vinagre", R.string.ingredient_vinagre, listOf("vinagre", "vinegar"), listOf("en:vinegars")),
        Ingredient("caldo", R.string.ingredient_caldo, listOf("caldo"), listOf("en:bouillon-cubes", "en:broths")),
        Ingredient("pimenta", R.string.ingredient_pimenta, listOf("pimenta", "pepper"), listOf("en:black-peppers")),
        Ingredient("canela", R.string.ingredient_canela, listOf("canela", "cinnamon"), listOf("en:cinnamon")),
        Ingredient("oregaos", R.string.ingredient_oregaos, listOf("oregaos", "oregano"), listOf("en:oregano")),
        Ingredient("louro", R.string.ingredient_louro, listOf("louro"), listOf("en:bay-laurel")),
        Ingredient("azeitonas", R.string.ingredient_azeitonas, listOf("azeitonas", "azeitona", "olives"), listOf("en:olives")),
        Ingredient("molho_soja", R.string.ingredient_molho_soja, listOf("molho de soja", "soja sauce", "soy sauce"), listOf("en:soy-sauces")),
        Ingredient("piri_piri", R.string.ingredient_piri_piri, listOf("piri piri", "molho picante"), listOf("en:hot-sauces")),
        Ingredient("bechamel", R.string.ingredient_bechamel, listOf("bechamel", "molho bechamel"), listOf("en:bechamel-sauces")),
        Ingredient("pesto", R.string.ingredient_pesto, listOf("pesto"), listOf("en:pestos")),
        Ingredient("vinagre_balsamico", R.string.ingredient_vinagre_balsamico, listOf("vinagre balsamico", "balsamico"), listOf("en:balsamic-vinegars")),
        Ingredient("colorau", R.string.ingredient_colorau, listOf("colorau", "pimentao doce", "paprika"), listOf("en:paprika")),
        Ingredient("caril", R.string.ingredient_caril, listOf("caril", "curry"), listOf("en:curry-powders")),
        Ingredient("cominhos", R.string.ingredient_cominhos, listOf("cominhos", "cominho"), listOf("en:cumin")),
        Ingredient("noz_moscada", R.string.ingredient_noz_moscada, listOf("noz moscada"), listOf("en:nutmeg")),
        Ingredient("tomilho", R.string.ingredient_tomilho, listOf("tomilho"), listOf("en:thyme")),
        Ingredient("alecrim", R.string.ingredient_alecrim, listOf("alecrim"), listOf("en:rosemary")),
        Ingredient("manjericao", R.string.ingredient_manjericao, listOf("manjericao"), listOf("en:basils")),
        Ingredient("gengibre", R.string.ingredient_gengibre, listOf("gengibre", "ginger"), listOf("en:ginger")),
        Ingredient("malagueta", R.string.ingredient_malagueta, listOf("malagueta", "malaguetas"), listOf("en:chili-peppers")),
        Ingredient("alcaparras", R.string.ingredient_alcaparras, listOf("alcaparras"), listOf("en:capers")),

        // Frutos secos
        Ingredient("nozes", R.string.ingredient_nozes, listOf("nozes", "noz", "walnuts"), listOf("en:walnuts")),
        Ingredient("amendoas", R.string.ingredient_amendoas, listOf("amendoas", "amendoa", "almonds"), listOf("en:almonds")),
        Ingredient("amendoins", R.string.ingredient_amendoins, listOf("amendoins", "amendoim", "peanuts"), listOf("en:peanuts")),
        Ingredient("avelas", R.string.ingredient_avelas, listOf("avelas", "avela"), listOf("en:hazelnuts")),
        Ingredient("cajus", R.string.ingredient_cajus, listOf("cajus", "caju"), listOf("en:cashew-nuts")),
        Ingredient("pistacios", R.string.ingredient_pistacios, listOf("pistacios", "pistacio"), listOf("en:pistachios")),
        Ingredient("castanhas", R.string.ingredient_castanhas, listOf("castanhas", "castanha"), listOf("en:chestnuts")),

        // Legumes e verduras
        Ingredient("batata", R.string.ingredient_batata, listOf("batata", "batatas"), listOf("en:potatoes")),
        Ingredient("cebola", R.string.ingredient_cebola, listOf("cebola", "cebolas"), listOf("en:onions")),
        Ingredient("alho", R.string.ingredient_alho, listOf("alho"), listOf("en:garlic", "en:garlics")),
        Ingredient("tomate", R.string.ingredient_tomate, listOf("tomate", "tomates"), listOf("en:tomatoes", "en:canned-tomatoes")),
        Ingredient("cenoura", R.string.ingredient_cenoura, listOf("cenoura", "cenouras"), listOf("en:carrots")),
        Ingredient("cogumelos", R.string.ingredient_cogumelos, listOf("cogumelos", "cogumelo"), listOf("en:mushrooms")),
        Ingredient("alface", R.string.ingredient_alface, listOf("alface"), listOf("en:lettuces")),
        Ingredient("pepino", R.string.ingredient_pepino, listOf("pepino", "pepinos"), listOf("en:cucumbers")),
        Ingredient("pimento", R.string.ingredient_pimento, listOf("pimento", "pimentos"), listOf("en:sweet-peppers")),
        Ingredient("courgette", R.string.ingredient_courgette, listOf("courgette", "curgete", "abobrinha"), listOf("en:zucchini")),
        Ingredient("beringela", R.string.ingredient_beringela, listOf("beringela", "beringelas"), listOf("en:aubergines")),
        Ingredient("brocolos", R.string.ingredient_brocolos, listOf("brocolos", "brocolis"), listOf("en:broccoli")),
        Ingredient("couve", R.string.ingredient_couve, listOf("couve", "couves"), listOf("en:cabbages")),
        Ingredient("couve_flor", R.string.ingredient_couve_flor, listOf("couve flor"), listOf("en:cauliflowers")),
        Ingredient("espinafres", R.string.ingredient_espinafres, listOf("espinafres", "espinafre"), listOf("en:spinachs")),
        Ingredient("abobora", R.string.ingredient_abobora, listOf("abobora"), listOf("en:pumpkins")),
        Ingredient("alho_frances", R.string.ingredient_alho_frances, listOf("alho frances"), listOf("en:leeks")),
        Ingredient("feijao_verde", R.string.ingredient_feijao_verde, listOf("feijao verde"), listOf("en:green-beans")),
        Ingredient("salsa", R.string.ingredient_salsa, listOf("salsa"), listOf("en:parsley")),
        Ingredient("coentros", R.string.ingredient_coentros, listOf("coentros", "coentro"), listOf("en:coriander-leaves")),
        Ingredient("batata_doce", R.string.ingredient_batata_doce, listOf("batata doce"), listOf("en:sweet-potatoes")),
        Ingredient("nabo", R.string.ingredient_nabo, listOf("nabo", "nabos"), listOf("en:turnip")),
        Ingredient("rabanete", R.string.ingredient_rabanete, listOf("rabanete", "rabanetes"), listOf("en:radishes")),
        Ingredient("beterraba", R.string.ingredient_beterraba, listOf("beterraba"), listOf("en:beetroot")),
        Ingredient("aipo", R.string.ingredient_aipo, listOf("aipo"), listOf("en:celery")),
        Ingredient("rucula", R.string.ingredient_rucula, listOf("rucula"), listOf("en:rocket")),
        Ingredient("agriao", R.string.ingredient_agriao, listOf("agriao", "agrioes"), listOf("en:watercress")),
        Ingredient("couves_bruxelas", R.string.ingredient_couves_bruxelas, listOf("couves de bruxelas", "couve de bruxelas"), listOf("en:brussels-sprouts")),
        Ingredient("espargos", R.string.ingredient_espargos, listOf("espargos", "espargo"), listOf("en:asparagus")),
        Ingredient("favas", R.string.ingredient_favas, listOf("favas", "fava"), listOf("en:broad-beans")),
        Ingredient("chalotas", R.string.ingredient_chalotas, listOf("chalotas", "chalota"), listOf("en:shallots")),
        Ingredient("cebolinho", R.string.ingredient_cebolinho, listOf("cebolinho"), listOf("en:chives")),
        Ingredient("hortela", R.string.ingredient_hortela, listOf("hortela"), listOf("en:mint")),
        Ingredient("tofu", R.string.ingredient_tofu, listOf("tofu"), listOf("en:plain-tofu", "en:silken-tofu", "en:smoked-tofu")),

        // Fruta
        Ingredient("limao", R.string.ingredient_limao, listOf("limao", "limoes"), listOf("en:lemons")),
        Ingredient("maca", R.string.ingredient_maca, listOf("maca", "macas"), listOf("en:apples")),
        Ingredient("banana", R.string.ingredient_banana, listOf("banana", "bananas"), listOf("en:bananas")),
        Ingredient("laranja", R.string.ingredient_laranja, listOf("laranja", "laranjas"), listOf("en:oranges")),
        Ingredient("pera", R.string.ingredient_pera, listOf("pera", "peras", "pera rocha"), listOf("en:pears")),
        Ingredient("morango", R.string.ingredient_morango, listOf("morango", "morangos"), listOf("en:strawberries")),
        Ingredient("uvas", R.string.ingredient_uvas, listOf("uvas", "uva"), listOf("en:grapes")),
        Ingredient("kiwi", R.string.ingredient_kiwi, listOf("kiwi", "kiwis"), listOf("en:kiwifruits")),
        Ingredient("ananas", R.string.ingredient_ananas, listOf("ananas"), listOf("en:pineapples")),
        Ingredient("abacate", R.string.ingredient_abacate, listOf("abacate", "abacates"), listOf("en:avocados")),
        Ingredient("manga", R.string.ingredient_manga, listOf("manga", "mangas"), listOf("en:mangoes")),
        Ingredient("pessego", R.string.ingredient_pessego, listOf("pessego", "pessegos"), listOf("en:peaches")),
        Ingredient("frutos_vermelhos", R.string.ingredient_frutos_vermelhos, listOf("frutos vermelhos", "mirtilos", "framboesas"), listOf("en:berries")),
        Ingredient("lima", R.string.ingredient_lima, listOf("lima", "limas"), listOf("en:limes")),
        Ingredient("tangerina", R.string.ingredient_tangerina, listOf("tangerina", "tangerinas", "clementina", "clementinas"), listOf("en:mandarins", "en:clementines")),
        Ingredient("melao", R.string.ingredient_melao, listOf("melao", "meloa"), listOf("en:melons")),
        Ingredient("melancia", R.string.ingredient_melancia, listOf("melancia"), listOf("en:watermelons")),
        Ingredient("cerejas", R.string.ingredient_cerejas, listOf("cerejas", "cereja"), listOf("en:cherries")),
        Ingredient("ameixas", R.string.ingredient_ameixas, listOf("ameixas", "ameixa"), listOf("en:plums")),
        Ingredient("figos", R.string.ingredient_figos, listOf("figos", "figo"), listOf("en:figs")),
        Ingredient("roma", R.string.ingredient_roma, listOf("roma", "romas"), listOf("en:pomegranates")),
        Ingredient("coco", R.string.ingredient_coco, listOf("coco", "coco ralado"), listOf("en:coconuts")),
        Ingredient("maracuja", R.string.ingredient_maracuja, listOf("maracuja"), listOf("en:passion-fruits")),
        Ingredient("papaia", R.string.ingredient_papaia, listOf("papaia"), listOf("en:papayas")),
        Ingredient("damasco", R.string.ingredient_damasco, listOf("damasco", "damascos", "alperce", "alperces"), listOf("en:apricots")),
        Ingredient("marmelo", R.string.ingredient_marmelo, listOf("marmelo", "marmelos"), listOf("en:quinces")),

        // Carne
        Ingredient("frango", R.string.ingredient_frango, listOf("frango", "chicken"), listOf("en:chickens")),
        Ingredient("carne_vaca", R.string.ingredient_carne_vaca, listOf("vaca", "novilho", "beef"), listOf("en:beef")),
        Ingredient("porco", R.string.ingredient_porco, listOf("porco", "pork"), listOf("en:pork")),
        Ingredient("fiambre", R.string.ingredient_fiambre, listOf("fiambre"), listOf("en:hams")),
        Ingredient("peru", R.string.ingredient_peru, listOf("peru", "turkey"), listOf("en:turkeys")),
        Ingredient("presunto", R.string.ingredient_presunto, listOf("presunto", "serrano"), listOf("en:cured-hams", "en:serrano-ham")),
        Ingredient("chourico", R.string.ingredient_chourico, listOf("chourico", "chorizo"), listOf("en:chorizos")),
        Ingredient("bacon", R.string.ingredient_bacon, listOf("bacon"), listOf("en:bacon")),
        Ingredient("salsichas", R.string.ingredient_salsichas, listOf("salsichas", "salsicha"), listOf("en:sausages")),
        Ingredient("borrego", R.string.ingredient_borrego, listOf("borrego", "cordeiro"), listOf("en:lamb-meat")),
        Ingredient("coelho", R.string.ingredient_coelho, listOf("coelho"), listOf("en:rabbit-meat")),
        Ingredient("pato", R.string.ingredient_pato, listOf("pato"), listOf("en:ducks")),
        Ingredient("hamburguer", R.string.ingredient_hamburguer, listOf("hamburguer", "hamburgueres", "burger"), listOf("en:hamburgers")),
        Ingredient("almondegas", R.string.ingredient_almondegas, listOf("almondegas", "almondega"), listOf()),
        Ingredient("alheira", R.string.ingredient_alheira, listOf("alheira", "alheiras"), listOf()),
        Ingredient("morcela", R.string.ingredient_morcela, listOf("morcela", "morcelas"), listOf()),
        Ingredient("mortadela", R.string.ingredient_mortadela, listOf("mortadela"), listOf("en:mortadella")),
        Ingredient("salame", R.string.ingredient_salame, listOf("salame", "salami"), listOf("en:salami")),

        // Peixe e marisco
        Ingredient("atum", R.string.ingredient_atum, listOf("atum", "tuna"), listOf("en:tunas")),
        Ingredient("bacalhau", R.string.ingredient_bacalhau, listOf("bacalhau"), listOf("en:cods")),
        Ingredient("salmao", R.string.ingredient_salmao, listOf("salmao", "salmon"), listOf("en:salmons")),
        Ingredient("sardinhas", R.string.ingredient_sardinhas, listOf("sardinhas", "sardinha"), listOf("en:sardines")),
        Ingredient("cavala", R.string.ingredient_cavala, listOf("cavala", "cavalas"), listOf("en:mackerels")),
        Ingredient("pescada", R.string.ingredient_pescada, listOf("pescada"), listOf("en:hake")),
        Ingredient("camarao", R.string.ingredient_camarao, listOf("camarao", "camaroes"), listOf("en:shrimps", "en:prawns")),
        Ingredient("lulas", R.string.ingredient_lulas, listOf("lulas", "lula"), listOf("en:squid")),
        Ingredient("polvo", R.string.ingredient_polvo, listOf("polvo"), listOf("en:common-octopus")),
        Ingredient("dourada", R.string.ingredient_dourada, listOf("dourada", "douradas"), listOf("en:gilthead-seabream", "en:seabreams")),
        Ingredient("robalo", R.string.ingredient_robalo, listOf("robalo", "robalos"), listOf("en:bass", "en:european-bass")),
        Ingredient("carapau", R.string.ingredient_carapau, listOf("carapau", "carapaus"), listOf("en:horse-mackerel")),
        Ingredient("truta", R.string.ingredient_truta, listOf("truta", "trutas"), listOf("en:trouts")),
        Ingredient("linguado", R.string.ingredient_linguado, listOf("linguado"), listOf("en:common-sole")),
        Ingredient("choco", R.string.ingredient_choco, listOf("choco", "chocos"), listOf("en:cuttlefish")),
        Ingredient("mexilhao", R.string.ingredient_mexilhao, listOf("mexilhao", "mexilhoes"), listOf("en:mussels")),
        Ingredient("ameijoas", R.string.ingredient_ameijoas, listOf("ameijoas", "ameijoa"), listOf("en:clam")),
        Ingredient("surimi", R.string.ingredient_surimi, listOf("delicias do mar", "surimi", "paus de caranguejo"), listOf("en:surimi"))
    )

    fun findByKey(key: String?): Ingredient? {
        if (key == null)
            return null

        for (ingredient in all){
            if (ingredient.key == key)
                return ingredient
        }
        return null
    }

    // Atribuir ingredientKey atraves de correpondência entre tags ou nome
    fun suggestKey(categoryTags: List<String>, name: String): String? {
        val fromCategories = keyFromCategories(categoryTags)
        if (fromCategories != null)
            return fromCategories

        return keyFromName(name)
    }

    private fun keyFromCategories(tags: List<String>): String? {
        /*
        A API fornece as categorias da mais geral para a mais especifica,
        começa-se pelas mais especificas primeiro
        */
        for (i in tags.indices.reversed()) {
            val tag = tags[i]
            for (ingredient in all){
                if (ingredient.categories.contains(tag))
                    return ingredient.key
            }
        }
        return null
    }

    private fun keyFromName(name: String): String? {
        // Adicionar espaços em cada lado para procurar palavras inteiras
        val text = " " + simplify(name) + " "
        if (text.isBlank())
            return null

        var bestKey: String? = null
        var bestPosition = 0
        var bestLength = 0

        for (ingredient in all) {
            for (synonym in ingredient.synonyms) {
                val word = " " + simplify(synonym) + " "
                val position = text.indexOf(word)
                if (position >= 0) {
                    val first = bestKey == null
                    val earlier = position < bestPosition
                    val longer = position == bestPosition && word.length > bestLength
                    if (first || earlier || longer) {
                        bestKey = ingredient.key
                        bestPosition = position
                        bestLength = word.length
                    }
                }
            }
        }
        return bestKey
    }

    // Passa a minúsculas, tira acentos e troca pontuação por espaços
    private fun simplify(text: String): String {
        val result = StringBuilder()
        for (c in text.lowercase()) {
            when (c) {
                'á', 'à', 'â', 'ã' -> result.append('a')
                'ó', 'ô', 'õ' -> result.append('o')
                'é', 'ê' -> result.append('e')
                'í' -> result.append('i')
                'ú' -> result.append('u')
                'ç' -> result.append('c')
                else -> {
                    if (c.isLetterOrDigit())
                        result.append(c)
                    else
                        result.append(' ')
                }
            }
        }
        return result.toString()
    }
}