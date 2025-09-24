import requests
from bs4 import BeautifulSoup
import pyrebase

#give header 
headers = {'User-Agent':'Mozilla/5.0'}

#Create empty dictionary to save all news data

all_news_data={}

#create session

with requests.Session() as session:
	session.headers = headers

	#scrap data from this link
	soup = BeautifulSoup(session.get("https://phys.org/earth-news/").text,"html.parser")

	#create empty list to save all new links
	news_list=[]

	for news_div in soup.select(".news-link"):
		news_list.append(news_div.get("href"))

	i = 1
	#lets check for first 2 links
	for url in news_list[:10]:
		soup = BeautifulSoup(session.get(url).text,"html.parser")
		myDivs = soup.findAll("div",{"class":"mt-4 article-main"})

		all_news_data[i] = [url,
							soup.select_one(".article-img").select_one("img").get("src"),
							soup.select_one(".article-img").select_one("img").get("alt"),
							soup.select_one(".article-img").select_one("img").get("title").split("Credit")[0].strip(),
							(myDivs[0].text).strip().split("\n")[3] ]
		i+=1

config = {
	"apiKey": "",
    "authDomain": "",
    "databaseURL": "",
    "storageBucket": "",
}
firebase = pyrebase.initialize_app(config)
#firebase database connection
db = firebase.database()

for i in all_news_data:
	data = {"newslink":all_news_data[i][0],
			"imagelink":all_news_data[i][1],
			"head":all_news_data[i][2],
			"title":all_news_data[i][3],
			"desc":all_news_data[i][4]}
	result = db.child("News").child(i).set(data)
	print(result)

