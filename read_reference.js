const AdmZip = require('adm-zip');

try {
    const zip = new AdmZip('E:\\demo2\\第六章参考.docx');
    const documentXml = zip.readAsText('word/document.xml');
    
    const paragraphs = documentXml.split(/<\/w:p>/);
    let result = [];
    
    paragraphs.forEach(para => {
        const texts = para.match(/<w:t[^>]*>([^<]*)<\/w:t>/g);
        if (texts) {
            const paragraphText = texts.map(t => {
                const match = t.match(/<w:t[^>]*>([^<]*)<\/w:t>/);
                return match ? match[1] : '';
            }).join('');
            
            if (paragraphText.trim()) {
                result.push(paragraphText);
            }
        }
    });
    
    console.log(result.join('\n'));
} catch (err) {
    console.error('错误:', err);
}
