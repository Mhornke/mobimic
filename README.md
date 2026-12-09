#### Pré-requisitos
Para executar esse app em sua maquina e testá-lo é nescessario e executar na mesma rede o `Android Studio` ou baixar e instalar o `APK` em seu Celular, baixar o `Receiver.py` ou `Receiver.exe` dos arquivos do repositoiro e baixar o `Virtual Audio Cable (VAC)` em seu PC

Caso não tenha ou não saiba como baixar o `Android Studio` sigua os passos da pagina oficial 
[Instalar Android Studio]{https://developer.android.com/studio/install?hl=pt-br}

Caso não tenha o `Virtual Audio Cable (VAC)`, Opte pelo o Pacote VAC Lite, não baixe o Trial
[Virtual Audio Cable (VAC)](https://vac.muzychenko.net/en/download.htm)

Para baixar o `APK` do app MobiMic 
[Release APK](https://github.com/Mhornke/mobimic/releases/tag/v1.0.0)

Caso não tenha o `Python` para executar o arquivo `.py`
[Download Python](https://www.python.org/downloads/)

#### Passo a Passo
Etapas para executar:
- 1: Inicie o executavel `Receiver.exe` com dois cliques e clique no link azul da tela do `Windows Defender` e aceite, sefor usar o arquivo `receiver.py` é nescessario ter o `Python` instalado em sua maquina,
se tiver, abra o `terminal` dentro da pasta raiz `receiver.py`, digite:
```
pip install sounddevice
pip install numpy
Python receiver.py
```
Caso não tenha o Python para executar o arquivo .py
[Download Python](https://www.python.org/downloads/)

Apos executar o arquivo, abrira um Terminal de comando com o texto
```
"Escutando em 0.0.0.0:50005..."
```
não feche-o
- 2: Selecionar o cabo Virtual como microfone de entrada no Windows, Discord ou OBS

- 3: Agora abra o app no celular ou no emulador android no computador e ensira seu ip
>[!IMPORTANT]
> **caso não saiba o seu ip**  Pressione os botões `WINDOWS + R`, dentro da caixa de texto, digite cmd e dê enter, digite ipconfig, copie o ip do campo `IPV4` e cole dentro do app em "IP do PC", ele salvara automatico



Apos já conectado ao seu Pc e com o receiver "escutando" cliques no botão de microfone no app e pronto 
