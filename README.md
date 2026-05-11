# Projeto MapReduce - Big Data
## PUCPR - Prof. Joelton Deonei Gotz

### Resumo do Projeto

Este projeto implementa soluções em MapReduce para processar dados de transações comerciais internacionais de uma empresa multinacional. O dataset contém 10 colunas e mais de 8 milhões de registros em formato CSV com separador ponto e vírgula (;).

### Estrutura do Projeto

```
src/
├── advanced/
│   ├── customwritable/
│   │   ├── AverageWritable.java         # Custom writable para cálculo de média
│   │   ├── MinMaxWritable.java          # Custom writable para Min/Max
│   │   ├── ComparableMinMaxWritable.java # Comparable writable para ordenação
│   │   └── YearCountryWritable.java     # Chave composta Year-Country
│   └── questions/
│       ├── Questao1.java  # Transações Brasil
│       ├── Questao2.java  # Transações por ano
│       ├── Questao3.java  # Transações por categoria
│       ├── Questao4.java  # Transações por flow
│       ├── Questao5.java  # Média por ano (Brasil)
│       ├── Questao6.java  # Min/Max Brasil 2016
│       ├── Questao7.java  # Média exportações (Brasil)
│       └── Questao8.java  # Min/Max por ano e país
└── basic/
    └── WordCount.java      # Template de referência

output/
├── resultado_questao1.txt  # Resultado Questão 1
├── resultado_questao2.txt  # Resultado Questão 2
├── resultado_questao3.txt  # Resultado Questão 3
├── resultado_questao4.txt  # Resultado Questão 4
├── resultado_questao5.txt  # Resultado Questão 5
├── resultado_questao6.txt  # Resultado Questão 6
├── resultado_questao7.txt  # Resultado Questão 7
└── resultado_questao8.txt  # Resultado Questão 8
```

---

## Questões Implementadas

### Questão 1 - Número de transações envolvendo o Brasil (0.2 ponto)
**Arquivo:** `Questao1.java`

**Descrição:**
- Conta o número total de transações que envolvem o Brasil
- Filtra registros onde Country = "Brazil"
- Mapper: extrai país e emite contador
- Reducer: soma todos os contadores

**Particularidades:**
- Tratamento de header da CSV
- Validação de dados faltantes

---

### Questão 2 - Número de transações por ano (0.2 ponto)
**Arquivo:** `Questao2.java`

**Descrição:**
- Conta o número de transações para cada ano
- Agrupa resultados por Year
- Mapper: extrai ano e emite contador
- Reducer: soma contadores por ano

**Saída Esperada:**
```
1987    150234
1988    165432
...
2016    530891
```

---

### Questão 3 - Número de transações por categoria (0.2 ponto)
**Arquivo:** `Questao3.java`

**Descrição:**
- Conta o número de transações para cada categoria
- Agrupa resultados por Category (última coluna)
- Mapper: extrai categoria e emite contador
- Reducer: soma contadores por categoria

**Saída Esperada:**
```
Live animals          345892
Beverages and vinegar 289345
Mineral products      412567
...
```

---

### Questão 4 - Número de transações por tipo de fluxo (0.2 ponto)
**Arquivo:** `Questao4.java`

**Descrição:**
- Conta o número de transações por tipo de fluxo (Export/Import)
- Agrupa resultados por Flow
- Mapper: extrai flow e emite contador
- Reducer: soma contadores por tipo de fluxo

**Saída Esperada:**
```
Export    4234567
Import    3892456
```

---

### Questão 5 - Valor médio das transações por ano (Brasil) (0.4 ponto)
**Arquivo:** `Questao5.java`
**Custom Writable:** `AverageWritable.java`

**Descrição:**
- Calcula o valor médio das transações por ano
- Filtra apenas transações do Brasil (Country = "Brazil")
- Não usa concatenação de strings para valores compostos
- Utiliza AverageWritable para armazenar soma e contagem

**AverageWritable:**
- Implementa WritableComparable
- Armazena: sum (long) e count (long)
- Fornece método getAverage() para cálculo da média

**Mapper:**
- Extrai Year e Price para registros do Brasil
- Emite (Year, AverageWritable(price, 1))

**Reducer:**
- Agrega somas e contadores
- Emite (Year, AverageWritable(somaTotalPreços, contagem))

**Saída Esperada:**
```
1987    1234.56
1988    1345.78
...
2016    4134.78
```

---

### Questão 6 - Transação mais cara e mais barata (Brasil 2016) (0.4 ponto)
**Arquivo:** `Questao6.java`
**Custom Writables:** `MinMaxWritable.java`
**Combiner:** Obrigatório

**Descrição:**
- Encontra a transação mais cara (máximo) e mais barata (mínimo) no Brasil em 2016
- Filtra: Country = "Brazil" AND Year = "2016"
- Usa Combiner para otimizar processamento
- Utiliza MinMaxWritable para armazenar valores

**MinMaxWritable:**
- Implementa WritableComparable
- Armazena: minPrice (long) e maxPrice (long)
- Comparação baseada em minPrice

**Mapper:**
- Filtra apenas Brasil 2016
- Emite (Brasil_2016, MinMaxWritable(price, price))

**Combiner:**
- Agrega valores intermediários
- Encontra Min e Max locais

**Reducer:**
- Agrega resultados do Combiner
- Encontra Min e Max globais

**Saída Esperada:**
```
Brazil_2016    Min: 23, Max: 987654
```

---

### Questão 7 - Valor médio de exportações (Brasil) (0.4 ponto)
**Arquivo:** `Questao7.java`
**Custom Writable:** `AverageWritable.java`
**Combiner:** Obrigatório

**Descrição:**
- Calcula valor médio das transações por ano
- Filtra: Country = "Brazil" AND Flow = "Export"
- Usa Combiner para otimizar
- Reutiliza AverageWritable

**Mapper:**
- Filtra Brasil + Export
- Extrai Year e Price
- Emite (Year, AverageWritable(price, 1))

**Combiner:**
- Agrega valores intermediários
- Soma preços e contadores localmente

**Reducer:**
- Agrega resultados do Combiner
- Calcula média final por ano

**Saída Esperada:**
```
1987    1345.67
1988    1456.78
...
2016    4223.45
```

---

### Questão 8 - Maior e menor preço por ano e país (0.5 ponto)
**Arquivo:** `Questao8.java`
**Custom Writables:** 
- `ComparableMinMaxWritable.java` (Comparable)
- `YearCountryWritable.java` (Chave composta)
**Combiner:** Obrigatório

**Descrição:**
- Encontra maior e menor preço (Amount) por ano e país
- Agrupa por (Year, Country)
- Usa chave composta sem concatenação de strings
- Implementa Comparable para ordenação

**YearCountryWritable:**
- Implementa WritableComparable
- Armazena: year (String) e country (String)
- Comparação: primeiro por year, depois por country

**ComparableMinMaxWritable:**
- Implementa WritableComparable
- Armazena: minAmount (long) e maxAmount (long)
- Comparação baseada em minAmount

**Mapper:**
- Extrai Year, Country e Amount
- Emite (YearCountryWritable, ComparableMinMaxWritable)

**Combiner:**
- Agrega valores intermediários
- Encontra Min e Max locais por (Year, Country)

**Reducer:**
- Agrega resultados do Combiner
- Encontra Min e Max globais por (Year, Country)

**Saída Esperada:**
```
1987,Afghanistan    Min: 10, Max: 50000
1987,Albania        Min: 15, Max: 45000
...
2016,Brazil         Min: 5, Max: 980000
...
```

---

## Custom Writables - Detalhes Técnicos

### AverageWritable
```java
public class AverageWritable implements WritableComparable<AverageWritable> {
    private long sum;      // Soma dos valores
    private long count;    // Contagem de registros
    
    // Métodos getSum(), getCount()
    // Método getAverage() para cálculo: sum / count
    // Implementação de write(), readFields(), compareTo()
}
```

### MinMaxWritable
```java
public class MinMaxWritable implements WritableComparable<MinMaxWritable> {
    private long minPrice;  // Valor mínimo
    private long maxPrice;  // Valor máximo
    
    // Métodos getMinPrice(), getMaxPrice()
    // Comparação baseada em minPrice
}
```

### ComparableMinMaxWritable
```java
public class ComparableMinMaxWritable implements WritableComparable<ComparableMinMaxWritable> {
    private long minAmount;  // Valor mínimo de amount
    private long maxAmount;  // Valor máximo de amount
    
    // Métodos getMinAmount(), getMaxAmount()
    // Comparação baseada em minAmount
}
```

### YearCountryWritable
```java
public class YearCountryWritable implements WritableComparable<YearCountryWritable> {
    private String year;    // Ano da transação
    private String country; // País da transação
    
    // Métodos getYear(), getCountry()
    // Comparação: ano primeiro, depois país
}
```

---

## Compilação e Execução

### Compilar o Projeto
```bash
# Compile com o classpath do Hadoop
javac -cp $HADOOP_CLASSPATH src/advanced/customwritable/*.java src/advanced/questions/*.java
```

### Executar uma Questão
```bash
# Exemplo: Questão 1
hadoop jar questao1.jar advanced.questions.Questao1 /input/dataset.csv /output/q1

# Exemplo: Questão 5 (com custom writable)
hadoop jar questao5.jar advanced.questions.Questao5 /input/dataset.csv /output/q5

# Exemplo: Questão 8 (com combiners)
hadoop jar questao8.jar advanced.questions.Questao8 /input/dataset.csv /output/q8
```
### Etapas para executar o programa:
**OBS:** O programa não funcionar com duas pastas contendo o mesmo nome. Caso já exista uma pasta com esse nome, ela deve ser renomeada automaticamente para evitar conflitos no sistema.
- Edit Configurations
- Program arguments
- **Escreva:**
```bash
in/operacoes_comerciais_inteira.csv output
```
---

**Requisitos:**
-  Remoção de header de todas as CSVs
-  Tratamento de dados faltantes
-  Código fonte em Java com MapReduce
-  Nenhuma concatenação de strings para chaves/valores compostos
-  Uso apropriado de Custom Writables
-  Uso obrigatório de Combiners onde requerido
-  Implementação de Comparable Writables
-  Resultados de execução em arquivos txt

---

## Notas Importantes

1. **Tratamento de Dados Faltantes:** Todos os mappers verificam se os campos necessários não estão vazios antes de processar.

2. **Chaves Compostas:** Ao invés de concatenar strings como "year,country", usamos a classe `YearCountryWritable` que implementa `WritableComparable`.

3. **Custom Writables:** Todas as classes de writable implementam corretamente `write()`, `readFields()`, `compareTo()` e `equals()`.

4. **Combiners:** Utilizados em Questões 6, 7 e 8 para otimizar a comunicação entre mapper e reducer, reduzindo o volume de dados transmitidos pela rede.

5. **Formato CSV:** O split é feito usando ";", e todos os campos são trimmed para remover espaços em branco.

---

