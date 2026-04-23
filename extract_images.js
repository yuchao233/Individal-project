const AdmZip = require('adm-zip');
const fs = require('fs');
const path = require('path');

const zip = new AdmZip('e:\\demo2\\第五章乱.docx');
zip.extractAllTo('e:\\demo2\\docx_extracted', true);

const documentXml = fs.readFileSync('e:\\demo2\\docx_extracted\\word\\document.xml', 'utf-8');

const imageMatches = [];
const textBoxMatches = [];

const textBoxRegex = /<w:t[^>]*>([^<]+)<\/w:t>/g;
const drawingRegex = /<wp:docPr[^>]*name="([^"]+)"[^>]*>/g;

const picRegex = /<a:blip[^>]*r:embed="([^"]+)"[^>]*>/g;
const imageRefs = [];
let match;
while ((match = picRegex.exec(documentXml)) !== null) {
    imageRefs.push(match[1]);
}

console.log('=== 图片引用ID ===');
console.log(imageRefs);

const relsXml = fs.readFileSync('e:\\demo2\\docx_extracted\\word\\_rels\\document.xml.rels', 'utf-8');
console.log('\n=== 图片文件映射 ===');
imageRefs.forEach(ref => {
    const relRegex = new RegExp(`Id="${ref}"[^>]*Target="([^"]+)"`);
    const relMatch = relsXml.match(relRegex);
    if (relMatch) {
        console.log(`${ref} -> ${relMatch[1]}`);
    }
});

const segments = documentXml.split(/<w:p[^>]*>/);
let currentImageTitle = '';
let imageCount = 0;

segments.forEach((seg, idx) => {
    if (seg.includes('<wp:docPr') && seg.includes('图片')) {
        imageCount++;
        const docPrMatch = seg.match(/<wp:docPr[^>]*name="([^"]+)"/);
        if (docPrMatch) {
            console.log(`\n图片 ${imageCount}: ${docPrMatch[1]}`);
        }
    }
    
    if (seg.includes('文本框') || seg.includes('txbxContent')) {
        const textMatches = seg.match(/<w:t[^>]*>([^<]*)<\/w:t>/g);
        if (textMatches) {
            const text = textMatches.map(t => t.replace(/<[^>]+>/g, '')).join('');
            if (text.includes('图5-')) {
                console.log(`标题: ${text}`);
            }
        }
    }
});

console.log('\n\n=== 提取所有图片标题 ===');
const titleRegex = /图5-\d+[^\s<]*/g;
const titles = documentXml.match(titleRegex);
if (titles) {
    const uniqueTitles = [...new Set(titles)];
    uniqueTitles.forEach(t => console.log(t));
}

const fullTitleRegex = /图5-\d+[^\s<]*/g;
const allTitles = documentXml.match(fullTitleRegex);
console.log('\n=== 完整标题列表 ===');
if (allTitles) {
    [...new Set(allTitles)].forEach(t => console.log(t));
}
